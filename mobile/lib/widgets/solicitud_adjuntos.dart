import 'dart:io';
import 'dart:typed_data';

import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:open_filex/open_filex.dart';
import 'package:path_provider/path_provider.dart';
import 'package:provider/provider.dart';

import '../models/adjunto.dart';
import '../providers/auth_provider.dart';
import '../theme/app_theme.dart';
import 'common.dart';

const _extensiones = ['pdf', 'jpg', 'jpeg', 'png', 'webp', 'doc', 'docx'];
const _maxBytes = 5 * 1024 * 1024;

/// Lista / sube / abre / elimina adjuntos de un permiso.
class SolicitudAdjuntosPanel extends StatefulWidget {
  const SolicitudAdjuntosPanel({
    super.key,
    required this.idSolicitud,
    this.idPaso,
    this.editable = false,
    this.requerido = false,
    this.onChanged,
  });

  final int idSolicitud;
  final int? idPaso;
  final bool editable;
  final bool requerido;
  final ValueChanged<List<Adjunto>>? onChanged;

  @override
  State<SolicitudAdjuntosPanel> createState() => _SolicitudAdjuntosPanelState();
}

class _SolicitudAdjuntosPanelState extends State<SolicitudAdjuntosPanel> {
  List<Adjunto> _items = [];
  bool _loading = true;
  bool _busy = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _reload();
  }

  @override
  void didUpdateWidget(covariant SolicitudAdjuntosPanel oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.idSolicitud != widget.idSolicitud) _reload();
  }

  Future<void> _reload() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final list =
          await context.read<AuthProvider>().listarAdjuntosPermiso(widget.idSolicitud);
      if (!mounted) return;
      setState(() => _items = list);
      widget.onChanged?.call(list);
    } catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.toString();
        _items = [];
      });
      widget.onChanged?.call(const []);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _elegirArchivo() async {
    if (_busy || !widget.editable) return;
    final result = await FilePicker.platform.pickFiles(
      type: FileType.custom,
      allowedExtensions: _extensiones,
      withData: false,
    );
    if (result == null || result.files.isEmpty || !mounted) return;
    final file = result.files.single;
    final path = file.path;
    if (path == null) {
      showMensaje(context, 'No se pudo leer el archivo seleccionado.', error: true);
      return;
    }
    if (file.size > _maxBytes) {
      showMensaje(context, 'El archivo no puede superar 5 MB.', error: true);
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await context.read<AuthProvider>().subirAdjuntoPermiso(
            idSolicitud: widget.idSolicitud,
            filePath: path,
            filename: file.name,
            contentType: file.extension == null
                ? null
                : _mimeDeExtension(file.extension!),
            idPaso: widget.idPaso,
          );
      if (!mounted) return;
      showMensaje(context, 'Archivo cargado.');
      await _reload();
    } catch (e) {
      if (mounted) {
        setState(() => _error = e.toString());
        showMensaje(context, e.toString(), error: true);
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  String? _mimeDeExtension(String ext) {
    return switch (ext.toLowerCase()) {
      'pdf' => 'application/pdf',
      'jpg' || 'jpeg' => 'image/jpeg',
      'png' => 'image/png',
      'webp' => 'image/webp',
      'doc' => 'application/msword',
      'docx' =>
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
      _ => null,
    };
  }

  Future<void> _abrir(Adjunto adj) async {
    setState(() => _busy = true);
    try {
      final bytes = await context
          .read<AuthProvider>()
          .descargarAdjuntoPermiso(widget.idSolicitud, adj.idAdjunto);
      if (!mounted) return;
      if (adj.esImagen) {
        await showDialog<void>(
          context: context,
          builder: (ctx) => _PreviewImagenDialog(
            nombre: adj.nombreOriginal,
            bytes: bytes,
          ),
        );
      } else {
        final dir = await getTemporaryDirectory();
        final out = File('${dir.path}/${adj.nombreOriginal}');
        await out.writeAsBytes(bytes, flush: true);
        await OpenFilex.open(out.path);
      }
    } catch (e) {
      if (mounted) showMensaje(context, e.toString(), error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _eliminar(Adjunto adj) async {
    final ok = await confirmar(
      context,
      titulo: 'Eliminar adjunto',
      mensaje: '¿Quitar «${adj.nombreOriginal}» de la solicitud?',
      aceptar: 'Eliminar',
      peligro: true,
    );
    if (!ok || !mounted) return;
    setState(() => _busy = true);
    try {
      await context
          .read<AuthProvider>()
          .eliminarAdjuntoPermiso(widget.idSolicitud, adj.idAdjunto);
      if (!mounted) return;
      showMensaje(context, 'Adjunto eliminado.');
      await _reload();
    } catch (e) {
      if (mounted) showMensaje(context, e.toString(), error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final muted = AppColors.mutedOf(context);
    return SectionCard(
      title: 'Sustento / adjuntos',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'PDF, JPG, PNG, WEBP o Word · máx. 5 MB'
            '${widget.requerido ? ' · obligatorio para este paso' : ''}',
            style: TextStyle(fontSize: 12, color: muted),
          ),
          if (widget.editable) ...[
            const SizedBox(height: 12),
            OutlinedButton.icon(
              onPressed: _busy ? null : _elegirArchivo,
              icon: _busy
                  ? const SizedBox(
                      width: 16,
                      height: 16,
                      child: CircularProgressIndicator(strokeWidth: 2),
                    )
                  : const Icon(Icons.upload_file_outlined),
              label: Text(_busy ? 'Subiendo…' : 'Subir archivo'),
            ),
          ],
          if (_error != null) ...[
            const SizedBox(height: 8),
            Text(_error!, style: const TextStyle(color: AppColors.danger, fontSize: 13)),
          ],
          const SizedBox(height: 12),
          if (_loading)
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 8),
              child: LinearProgressIndicator(),
            )
          else if (_items.isEmpty)
            Text(
              widget.editable
                  ? 'Aún no hay archivos. Suba el sustento si el trámite lo exige.'
                  : 'Sin adjuntos en esta solicitud.',
              style: TextStyle(color: muted),
            )
          else
            ..._items.map(
              (adj) => _AdjuntoTile(
                adjunto: adj,
                busy: _busy,
                editable: widget.editable,
                onOpen: () => _abrir(adj),
                onDelete: () => _eliminar(adj),
              ),
            ),
        ],
      ),
    );
  }
}

class _AdjuntoTile extends StatelessWidget {
  const _AdjuntoTile({
    required this.adjunto,
    required this.busy,
    required this.editable,
    required this.onOpen,
    required this.onDelete,
  });

  final Adjunto adjunto;
  final bool busy;
  final bool editable;
  final VoidCallback onOpen;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final tokens = AppColors.tokens(context);
    return Container(
      margin: const EdgeInsets.only(bottom: 8),
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
      decoration: BoxDecoration(
        border: Border.all(color: tokens.line),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Row(
        children: [
          Icon(
            adjunto.esImagen ? Icons.image_outlined : Icons.insert_drive_file_outlined,
            color: tokens.iconTint,
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  adjunto.nombreOriginal,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: TextStyle(fontWeight: FontWeight.w700, color: tokens.ink),
                ),
                Text(
                  [
                    adjunto.tamanioLegible,
                    if (adjunto.usuarioCarga != null) adjunto.usuarioCarga!,
                  ].join(' · '),
                  style: TextStyle(fontSize: 12, color: tokens.muted),
                ),
              ],
            ),
          ),
          IconButton(
            tooltip: 'Abrir',
            onPressed: busy ? null : onOpen,
            icon: const Icon(Icons.visibility_outlined),
          ),
          if (editable)
            IconButton(
              tooltip: 'Eliminar',
              onPressed: busy ? null : onDelete,
              icon: const Icon(Icons.delete_outline, color: AppColors.danger),
            ),
        ],
      ),
    );
  }
}

class _PreviewImagenDialog extends StatelessWidget {
  const _PreviewImagenDialog({required this.nombre, required this.bytes});

  final String nombre;
  final Uint8List bytes;

  @override
  Widget build(BuildContext context) {
    return Dialog(
      insetPadding: const EdgeInsets.all(16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 14, 8, 8),
            child: Row(
              children: [
                Expanded(
                  child: Text(
                    nombre,
                    style: const TextStyle(fontWeight: FontWeight.w700),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
                IconButton(
                  onPressed: () => Navigator.pop(context),
                  icon: const Icon(Icons.close),
                ),
              ],
            ),
          ),
          Flexible(
            child: InteractiveViewer(
              child: Image.memory(bytes, fit: BoxFit.contain),
            ),
          ),
          const SizedBox(height: 12),
        ],
      ),
    );
  }
}
