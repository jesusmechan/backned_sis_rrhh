import 'dart:async';
import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:http/http.dart' as http;
import 'package:http_parser/http_parser.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../config/api_config.dart';
import '../models/usuario.dart';

class ApiException implements Exception {
  ApiException(this.message, {this.statusCode});

  final String message;
  final int? statusCode;

  bool get sinConexion => statusCode == null;

  @override
  String toString() => message;
}

class ApiClient {
  ApiClient({String? baseUrl}) : _baseUrlOverride = baseUrl;

  final String? _baseUrlOverride;
  String? _baseUrl;

  Future<String> get baseUrl async {
    if (_baseUrlOverride != null) return _baseUrlOverride;
    _baseUrl ??= await ApiConfig.resolveBaseUrl();
    return _baseUrl!;
  }

  String get baseUrlLabel => _baseUrl ?? _baseUrlOverride ?? ApiConfig.baseUrl;

  Future<void> prepareConnection() async {
    resetBaseUrl();
    _baseUrl = await ApiConfig.redetectBaseUrl();
  }

  /// Fija y comprueba la URL configurada (manual / preferida), sin saltar a otro host.
  Future<void> verifyConfiguredConnection() async {
    final configured = await ApiConfig.preferredBaseUrl();
    _baseUrl = configured;
    ApiConfig.setResolved(configured);
    if (!await ApiConfig.isReachable(configured)) {
      await ApiConfig.clearLastWorkingIf(configured);
      throw _sinConexion();
    }
    await ApiConfig.markReachable(configured);
  }

  Future<void> ensureReady() async {
    await baseUrl;
  }

  /// Aplica de inmediato una URL ya guardada (p. ej. tras Cambiar/Guardar).
  Future<void> applyConfiguredUrl() async {
    final configured = await ApiConfig.preferredBaseUrl();
    _baseUrl = configured;
    ApiConfig.setResolved(configured);
  }

  void resetBaseUrl() {
    _baseUrl = null;
    ApiConfig.resetResolved();
  }

  static const _accessKey = 'andina.access';
  static const _refreshKey = 'andina.refresh';
  static const _userKey = 'andina.user';

  static final _random = Random.secure();

  Future<String?>? _refreshing;

  void Function()? onSessionExpired;

  Future<String?> getAccessToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_accessKey);
  }

  Future<String?> getRefreshToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_refreshKey);
  }

  Future<Usuario?> getStoredUser() async {
    final prefs = await SharedPreferences.getInstance();
    final raw = prefs.getString(_userKey);
    if (raw == null) return null;
    return Usuario.fromJson(jsonDecode(raw) as Map<String, dynamic>);
  }

  Future<void> saveSession({
    required String accessToken,
    required String refreshToken,
    required Usuario usuario,
  }) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_accessKey, accessToken);
    await prefs.setString(_refreshKey, refreshToken);
    await prefs.setString(_userKey, jsonEncode(usuario.toJson()));
  }

  Future<void> saveUser(Usuario usuario) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_userKey, jsonEncode(usuario.toJson()));
  }

  Future<void> clearSession() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_accessKey);
    await prefs.remove(_refreshKey);
    await prefs.remove(_userKey);
  }

  static String newIdempotencyKey() =>
      List.generate(16, (_) => _random.nextInt(256).toRadixString(16).padLeft(2, '0')).join();

  Future<Uri> _uri(String path, [Map<String, String>? query]) async {
    final normalized = path.startsWith('/') ? path : '/$path';
    final root = await baseUrl;
    return Uri.parse('$root$normalized').replace(queryParameters: query);
  }

  Future<dynamic> get(String path, {Map<String, String>? query}) =>
      _send('GET', path, query: query);

  Future<dynamic> post(String path, {Object? body, String? idempotencyKey}) =>
      _send('POST', path, body: body, idempotencyKey: idempotencyKey);

  Future<dynamic> put(String path, {Object? body}) =>
      _send('PUT', path, body: body);

  Future<dynamic> delete(String path) => _send('DELETE', path);

  /// Descarga binaria (adjuntos).
  Future<Uint8List> getBytes(String path, {Map<String, String>? query}) async {
    final response = await _raw('GET', path, query: query, accept: '*/*');
    if (response.statusCode >= 400) {
      throw ApiException(
        _parseError(response.statusCode, utf8.decode(response.bodyBytes)),
        statusCode: response.statusCode,
      );
    }
    await ApiConfig.markReachable(await baseUrl);
    return response.bodyBytes;
  }

  /// Subida multipart (`archivo` + query opcional).
  Future<dynamic> postMultipart(
    String path, {
    required String fieldName,
    required String filePath,
    required String filename,
    String? contentType,
    Map<String, String>? query,
  }) async {
    return _sendMultipart(
      path,
      fieldName: fieldName,
      filePath: filePath,
      filename: filename,
      contentType: contentType,
      query: query,
    );
  }

  Future<void> ping() async {
    final root = await baseUrl;
    final wait = ApiConfig.waitFor(root);
    if (root.startsWith('https://')) {
      try {
        await http
            .get(
              await _uri('/actuator/health'),
              headers: {'Accept': 'application/json'},
            )
            .timeout(wait);
      } catch (_) {
        // El health solo despierta Render; el fallo real se mide en /publica.
      }
    }
    late http.Response response;
    try {
      response = await http
          .get(
            await _uri('/api/configuracion/publica'),
            headers: {'Accept': 'application/json'},
          )
          .timeout(wait);
    } on TimeoutException {
      throw ApiException(
        root.startsWith('https://')
            ? 'El servidor en la nube ($baseUrlLabel) no respondió a tiempo. '
                'En Render Free puede tardar ~1 min en despertar: espera y pulsa «Probar conexión» de nuevo.'
            : 'No hay conexión con el servidor ($baseUrlLabel).',
      );
    } on http.ClientException {
      throw _sinConexion();
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw ApiException(
        'El servidor no tiene la API disponible (HTTP ${response.statusCode}) en $baseUrlLabel.',
        statusCode: response.statusCode,
      );
    }
    await ApiConfig.markReachable(root);
  }

  Future<String?> _refreshAccess() {
    return _refreshing ??= _doRefresh().whenComplete(() => _refreshing = null);
  }

  Future<String?> _doRefresh() async {
    final refresh = await getRefreshToken();
    if (refresh == null) return null;
    final http.Response response;
    try {
      response = await http
          .post(
            await _uri('/api/auth/refresh'),
            headers: {'Content-Type': 'application/json'},
            body: jsonEncode({'refreshToken': refresh}),
          )
          .timeout(ApiConfig.timeout);
    } on TimeoutException {
      throw _sinConexion();
    } on http.ClientException {
      throw _sinConexion();
    }
    if (response.statusCode >= 400) {
      await clearSession();
      onSessionExpired?.call();
      return null;
    }
    final data = jsonDecode(utf8.decode(response.bodyBytes)) as Map<String, dynamic>;
    final usuario = Usuario.fromJson(data['usuario'] as Map<String, dynamic>);
    await saveSession(
      accessToken: data['accessToken'] as String,
      refreshToken: data['refreshToken'] as String,
      usuario: usuario,
    );
    await ApiConfig.markReachable(await baseUrl);
    return data['accessToken'] as String;
  }

  ApiException _sinConexion() {
    final label = baseUrlLabel;
    if (label.startsWith('https://')) {
      return ApiException(
        'No hay conexión con el servidor ($label). '
        'Si usas Render Free, abre el link en el navegador, espera a que despierte '
        '(~30–60 s) y vuelve a «Probar conexión».',
      );
    }
    return ApiException(
      'No hay conexión con el servidor ($label). '
      'Comprueba que el backend esté activo (:8080) y configura la IP de tu PC en '
      'Perfil → Servidor API o en login (Detectar auto / Guardar URL).',
    );
  }

  Future<bool> _redetectAndRetry() async {
    if (_baseUrlOverride != null) return false;
    resetBaseUrl();
    _baseUrl = await ApiConfig.redetectBaseUrl();
    return await ApiConfig.isReachable(_baseUrl!);
  }

  Future<http.Response> _raw(
    String method,
    String path, {
    Object? body,
    Map<String, String>? query,
    String? idempotencyKey,
    String accept = 'application/json',
    bool retriedAuth = false,
    bool retriedNetwork = false,
  }) async {
    final headers = <String, String>{'Accept': accept};
    if (body != null) headers['Content-Type'] = 'application/json';
    if (idempotencyKey != null) headers['Idempotency-Key'] = idempotencyKey;
    final token = await getAccessToken();
    if (token != null) headers['Authorization'] = 'Bearer $token';

    final uri = await _uri(path, query);
    final encoded = body == null ? null : jsonEncode(body);

    http.Response response;
    try {
      final Future<http.Response> request = switch (method) {
        'GET' => http.get(uri, headers: headers),
        'POST' => http.post(uri, headers: headers, body: encoded),
        'PUT' => http.put(uri, headers: headers, body: encoded),
        'DELETE' => http.delete(uri, headers: headers),
        _ => throw ApiException('Método no soportado: $method'),
      };
      response = await request.timeout(ApiConfig.timeout);
    } on TimeoutException {
      if (!retriedNetwork && await _redetectAndRetry()) {
        return _raw(
          method,
          path,
          body: body,
          query: query,
          idempotencyKey: idempotencyKey,
          accept: accept,
          retriedAuth: retriedAuth,
          retriedNetwork: true,
        );
      }
      throw _sinConexion();
    } on http.ClientException {
      if (!retriedNetwork && await _redetectAndRetry()) {
        return _raw(
          method,
          path,
          body: body,
          query: query,
          idempotencyKey: idempotencyKey,
          accept: accept,
          retriedAuth: retriedAuth,
          retriedNetwork: true,
        );
      }
      throw _sinConexion();
    }

    if (response.statusCode == 401 && !path.startsWith('/api/auth/') && !retriedAuth) {
      final next = await _refreshAccess();
      if (next != null) {
        return _raw(
          method,
          path,
          body: body,
          query: query,
          idempotencyKey: idempotencyKey,
          accept: accept,
          retriedAuth: true,
          retriedNetwork: retriedNetwork,
        );
      }
      throw ApiException('Su sesión expiró. Vuelva a ingresar.', statusCode: 401);
    }
    return response;
  }

  Future<dynamic> _send(
    String method,
    String path, {
    Object? body,
    Map<String, String>? query,
    String? idempotencyKey,
    bool retriedAuth = false,
    bool retriedNetwork = false,
  }) async {
    final response = await _raw(
      method,
      path,
      body: body,
      query: query,
      idempotencyKey: idempotencyKey,
      retriedAuth: retriedAuth,
      retriedNetwork: retriedNetwork,
    );

    if (response.statusCode == 204 || response.bodyBytes.isEmpty) {
      if (response.statusCode >= 200 && response.statusCode < 300) {
        await ApiConfig.markReachable(await baseUrl);
      }
      return null;
    }

    final text = utf8.decode(response.bodyBytes);
    if (response.statusCode >= 400) {
      throw ApiException(_parseError(response.statusCode, text), statusCode: response.statusCode);
    }

    await ApiConfig.markReachable(await baseUrl);
    final contentType = response.headers['content-type'] ?? '';
    if (contentType.contains('application/json')) return jsonDecode(text);
    return text;
  }

  Future<dynamic> _sendMultipart(
    String path, {
    required String fieldName,
    required String filePath,
    required String filename,
    String? contentType,
    Map<String, String>? query,
    bool retriedAuth = false,
    bool retriedNetwork = false,
  }) async {
    final headers = <String, String>{'Accept': 'application/json'};
    final token = await getAccessToken();
    if (token != null) headers['Authorization'] = 'Bearer $token';

    final uri = await _uri(path, query);
    late http.StreamedResponse streamed;
    try {
      final request = http.MultipartRequest('POST', uri);
      request.headers.addAll(headers);
      request.files.add(
        await http.MultipartFile.fromPath(
          fieldName,
          filePath,
          filename: filename,
          contentType: _mediaType(contentType, filename),
        ),
      );
      streamed = await request.send().timeout(ApiConfig.timeout);
    } on TimeoutException {
      if (!retriedNetwork && await _redetectAndRetry()) {
        return _sendMultipart(
          path,
          fieldName: fieldName,
          filePath: filePath,
          filename: filename,
          contentType: contentType,
          query: query,
          retriedAuth: retriedAuth,
          retriedNetwork: true,
        );
      }
      throw _sinConexion();
    } on http.ClientException {
      if (!retriedNetwork && await _redetectAndRetry()) {
        return _sendMultipart(
          path,
          fieldName: fieldName,
          filePath: filePath,
          filename: filename,
          contentType: contentType,
          query: query,
          retriedAuth: retriedAuth,
          retriedNetwork: true,
        );
      }
      throw _sinConexion();
    }

    final response = await http.Response.fromStream(streamed);
    if (response.statusCode == 401 && !path.startsWith('/api/auth/') && !retriedAuth) {
      final next = await _refreshAccess();
      if (next != null) {
        return _sendMultipart(
          path,
          fieldName: fieldName,
          filePath: filePath,
          filename: filename,
          contentType: contentType,
          query: query,
          retriedAuth: true,
          retriedNetwork: retriedNetwork,
        );
      }
      throw ApiException('Su sesión expiró. Vuelva a ingresar.', statusCode: 401);
    }

    if (response.statusCode == 204 || response.bodyBytes.isEmpty) {
      if (response.statusCode >= 200 && response.statusCode < 300) {
        await ApiConfig.markReachable(await baseUrl);
      }
      return null;
    }

    final text = utf8.decode(response.bodyBytes);
    if (response.statusCode >= 400) {
      throw ApiException(_parseError(response.statusCode, text), statusCode: response.statusCode);
    }
    await ApiConfig.markReachable(await baseUrl);
    final ct = response.headers['content-type'] ?? '';
    if (ct.contains('application/json')) return jsonDecode(text);
    return text;
  }

  MediaType? _mediaType(String? contentType, String filename) {
    final raw = (contentType ?? '').split(';').first.trim().toLowerCase();
    if (raw.isNotEmpty && raw != 'application/octet-stream' && raw.contains('/')) {
      try {
        return MediaType.parse(raw);
      } catch (_) {}
    }
    final ext = filename.contains('.') ? filename.split('.').last.toLowerCase() : '';
    return switch (ext) {
      'pdf' => MediaType('application', 'pdf'),
      'jpg' || 'jpeg' => MediaType('image', 'jpeg'),
      'png' => MediaType('image', 'png'),
      'webp' => MediaType('image', 'webp'),
      'doc' => MediaType('application', 'msword'),
      'docx' => MediaType(
          'application',
          'vnd.openxmlformats-officedocument.wordprocessingml.document',
        ),
      _ => null,
    };
  }

  String _parseError(int status, String text) {
    try {
      final body = jsonDecode(text);
      if (body is Map && body['message'] != null && body['message'].toString().isNotEmpty) {
        return body['message'].toString();
      }
    } catch (_) {}
    return switch (status) {
      403 => 'No tiene permiso para esta acción.',
      404 => 'No se encontró el registro.',
      429 => 'Demasiados intentos. Espere un minuto e inténtelo de nuevo.',
      >= 500 => 'El servidor tuvo un problema. Comprueba que el backend siga en ejecución.',
      _ => 'Error $status',
    };
  }
}
