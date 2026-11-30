import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../providers/auth_provider.dart';
import '../theme/app_theme.dart';
import '../widgets/common.dart';

class CambioPasswordScreen extends StatefulWidget {
  const CambioPasswordScreen({super.key});

  @override
  State<CambioPasswordScreen> createState() => _CambioPasswordScreenState();
}

class _CambioPasswordScreenState extends State<CambioPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _actualCtrl = TextEditingController();
  final _nuevaCtrl = TextEditingController();
  final _confirmaCtrl = TextEditingController();
  bool _show = false;
  bool _saving = false;
  String? _error;

  @override
  void dispose() {
    _actualCtrl.dispose();
    _nuevaCtrl.dispose();
    _confirmaCtrl.dispose();
    super.dispose();
  }

  Future<void> _guardar() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() {
      _saving = true;
      _error = null;
    });
    try {
      await context.read<AuthProvider>().cambiarPassword(
            actual: _actualCtrl.text,
            nueva: _nuevaCtrl.text,
          );
      if (!mounted) return;
      showMensaje(context, 'Contraseña actualizada.');
      Navigator.of(context).pop(true);
    } catch (e) {
      if (mounted) setState(() => _error = e.toString());
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final muted = AppColors.mutedOf(context);
    return Scaffold(
      appBar: AppBar(title: const Text('Cambiar contraseña')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text(
            'La nueva contraseña debe cumplir la política del sistema.',
            style: TextStyle(color: muted),
          ),
          const SizedBox(height: 16),
          ErrorBanner(_error),
          Form(
            key: _formKey,
            child: Column(
              children: [
                TextFormField(
                  controller: _actualCtrl,
                  obscureText: !_show,
                  enabled: !_saving,
                  decoration: const InputDecoration(
                    labelText: 'Contraseña actual',
                    prefixIcon: Icon(Icons.lock_outline),
                  ),
                  validator: (v) =>
                      (v == null || v.isEmpty) ? 'Indique la contraseña actual' : null,
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _nuevaCtrl,
                  obscureText: !_show,
                  enabled: !_saving,
                  decoration: InputDecoration(
                    labelText: 'Nueva contraseña',
                    prefixIcon: const Icon(Icons.lock_reset_outlined),
                    suffixIcon: IconButton(
                      onPressed: () => setState(() => _show = !_show),
                      icon: Icon(_show ? Icons.visibility_off : Icons.visibility),
                    ),
                  ),
                  validator: (v) {
                    if (v == null || v.isEmpty) return 'Indique la nueva contraseña';
                    if (v.length < 8) return 'Mínimo 8 caracteres';
                    return null;
                  },
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _confirmaCtrl,
                  obscureText: !_show,
                  enabled: !_saving,
                  decoration: const InputDecoration(
                    labelText: 'Confirmar nueva contraseña',
                    prefixIcon: Icon(Icons.check_circle_outline),
                  ),
                  validator: (v) {
                    if (v != _nuevaCtrl.text) return 'La confirmación no coincide';
                    return null;
                  },
                ),
                const SizedBox(height: 20),
                FilledButton(
                  onPressed: _saving ? null : _guardar,
                  child: Text(_saving ? 'Guardando…' : 'Actualizar contraseña'),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
