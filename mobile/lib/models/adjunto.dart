DateTime? _fecha(Object? v) => v == null ? null : DateTime.tryParse(v.toString());

class Adjunto {
  const Adjunto({
    required this.idAdjunto,
    required this.nombreOriginal,
    required this.contentType,
    required this.tamanioBytes,
    this.idPasoSolicitud,
    this.usuarioCarga,
    this.fechaCarga,
  });

  final int idAdjunto;
  final int? idPasoSolicitud;
  final String nombreOriginal;
  final String contentType;
  final int tamanioBytes;
  final String? usuarioCarga;
  final DateTime? fechaCarga;

  bool get esImagen {
    final tipo = contentType.split(';').first.trim().toLowerCase();
    if (tipo == 'image/jpeg' || tipo == 'image/png' || tipo == 'image/webp') {
      return true;
    }
    return RegExp(r'\.(jpe?g|png|webp)$', caseSensitive: false)
        .hasMatch(nombreOriginal);
  }

  String get tamanioLegible {
    if (tamanioBytes < 1024) return '$tamanioBytes B';
    if (tamanioBytes < 1024 * 1024) {
      return '${(tamanioBytes / 1024).toStringAsFixed(1)} KB';
    }
    return '${(tamanioBytes / (1024 * 1024)).toStringAsFixed(1)} MB';
  }

  factory Adjunto.fromJson(Map<String, dynamic> json) => Adjunto(
        idAdjunto: json['idAdjunto'] as int,
        idPasoSolicitud: (json['idPasoSolicitud'] as num?)?.toInt(),
        nombreOriginal: json['nombreOriginal'] as String? ?? 'archivo',
        contentType: json['contentType'] as String? ?? 'application/octet-stream',
        tamanioBytes: (json['tamanioBytes'] as num?)?.toInt() ?? 0,
        usuarioCarga: json['usuarioCarga'] as String?,
        fechaCarga: _fecha(json['fechaCarga']),
      );
}
