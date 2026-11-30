# Matriz de trazabilidad — RF-01 a RF-20

Por cada requerimiento funcional: pantalla (Unidad 2/3) → endpoint/clase (Unidad 3) → caso de prueba (Unidad 4).
Evidencia de la conexión entre las cuatro unidades del curso.

| RF | Pantalla (frontend) | Endpoint / clase (backend) | Caso(s) de prueba |
|----|----------------------|-----------------------------|--------------------|
| RF-01 | `Login.jsx` | `POST /api/auth/login` · `AuthController` → `AuthService` | CP-AUTH-01, CP-AUTH-02, CP-AUTH-IT-01..04 |
| RF-02 | `AuthContext.jsx` (refresh automático) | `POST /api/auth/refresh`, `POST /api/auth/logout` · `AuthController` | CP-AUTH-IT-05, CP-AUTH-IT-06 |
| RF-03 | `Perfil.jsx` | `GET/PUT /api/usuarios/me(/password)` · `UsuarioController` | CP-AUTH-IT-07, CP-AUTH-IT-08 (`SesionIntegrationIT`) |
| RF-04 | `Usuarios.jsx` | `/api/usuarios` · `UsuarioController` → `UsuarioService` | CP-USU-01 (ADMIN lista), CP-USU-02 (EMPLEADO 403) |
| RF-05 | `Menus.jsx`, menú dinámico de `AppShell.jsx` | `GET /api/sesion`, `/api/menus` · `SesionController`, `MenuAdminController` | CP-MEN-01 (menú distinto por rol) |
| RF-06 | `Empleados.jsx` | `/api/empleados` · `EmpleadoController` → `EmpleadoService` | CP-EMP-01 (RRHH lista), CP-EMP-02 (EMPLEADO 403) |
| RF-07 | `Empleados.jsx` (importar Excel) | `POST /api/empleados/carga-excel`, `GET .../plantilla-excel` · `EmpleadoController` → `CargaExcelService` | CP-EMP-03, `PoiExcelAdapterTest` |
| RF-08 | `Organigrama.jsx` | `/api/organigrama` · `OrganigramaController` → `OrganigramaService` + `OrganigramaReglas` | CP-ORG-01..04 (`OrganigramaReglasTest`), CP-ORG-IT-01 |
| RF-09 | `Contratos.jsx` | `/api/contratos`, `/saldo-vacaciones` · `ContratoController` → `ContratoService` | CP-CON-01 |
| RF-10 | `Permisos.jsx`, `PermisoNuevo.jsx`, `SolicitudAdjuntos.jsx` | `/api/permisos(/{id}/cancelar\|adjuntos)` · `PermisoController` → `SolicitudService` + `PermisoReglas` | CP-PER-U01..U07 (`PermisoReglasTest`), CP-PER-01, CP-PER-04 |
| RF-11 | `HorasExtras.jsx`, `HoraExtraNueva.jsx` | `/api/horas-extras` · `HoraExtraController` → `SolicitudService` + `HoraExtraReglas` | CP-HE-01..06 (`HoraExtraReglasTest`), CP-HE-IT-01 |
| RF-12 | `Bandeja.jsx`, `BandejaDecision.jsx` | `GET /api/bandeja`, `POST /api/pasos/{id}/aprobar\|rechazar` · `AprobacionController` → `SolicitudService` + `BandejaAsignacion` | CP-BAN-01..04 (`BandejaAsignacionTest`), CP-PER-02, CP-PER-03, CP-PER-05 |
| RF-13 | `Flujos.jsx`, `FlujoConfig.jsx`, `FlujoPasoConfig.jsx` | `/api/flujos` · `FlujoController` → `FlujoService` | CP-FLU-01 (config. de circuitos `CFG-PERMISO-*`) |
| RF-14 | `Marcar.jsx` | `POST /api/asistencias/marcar` · `AsistenciaController` → `AsistenciaService` | CP-ASI-01 (ingreso + 409 al duplicar) |
| RF-15 | `Asistencia.jsx` | `GET/PUT /api/asistencias` · `AsistenciaController` | CP-ASI-02 (RRHH consulta/corrige) |
| RF-16 | `Planillas.jsx` | `POST /api/planillas`, `/{id}/calcular` · `PlanillaController` → `PlanillaService` + `PlanillaCalculoPeruDinamico` | CP-PLA-01 (`PlanillaCalculoPeruDinamicoTest`, 16 casos), CP-PLA-02/03, CP-PLA-05 (403 EMPLEADO) |
| RF-17 | `PlanillaDetalle.jsx` | `POST /api/planillas/{id}/cerrar` · `PlanillaController` → genera `AsientoContable` | CP-PLA-03/04 (cierre + asiento) |
| RF-18 | `PlanillaDetalle.jsx` (descarga de boleta) | `GET /api/planillas/{id}/boletas(/{idDetalle})/pdf` · `BoletaPdfService` | CP-PLA-04 (PDF individual/masivo válido) |
| RF-19 | `Reportes.jsx` | `/api/reportes/...`, `/{tipo}/excel\|pdf` · `ReporteController` → `ReporteService` + `PoiExcelAdapter` | CP-REP-01 (pantalla), CP-REP-02 (Excel), CP-REP-03 (PDF), CP-REP-04 (403 EMPLEADO) |
| RF-20 | `Auditoria.jsx`, campana de notificaciones (`NotificationContext.jsx`) | `/api/notificaciones`, `/api/auditoria`, `/api/trazabilidad` · `NotificacionController`, `AuditoriaController` | CP-NOT-01 (notificación + registro de auditoría tras crear solicitud) |

**Clases de prueba referenciadas:**

- Unitarias de dominio (sin BD): `PermisoReglasTest`, `HoraExtraReglasTest`, `OrganigramaReglasTest`, `BandejaAsignacionTest`, `PlanillaCalculoPeruDinamicoTest`, `AuthServiceTest`, `LoginRequestValidationTest`, `PoiExcelAdapterTest`, `MantenimientoServiceTest`, `RateLimitFilterTest`.
- Integración (Spring + `rrhh_andina_it`): `AuthIntegrationIT`, `SesionIntegrationIT`, `FlujosNegocioIT` (circuito completo permisos/horas extras/planilla/reportes/control de acceso por rol), `SecurityAccessControlIT`, `SecurityAuthHardeningIT`, `SecurityHeadersIT`, `SecurityInjectionIT`.

Comando para regenerar evidencia: `cd backend && mvn verify` (ver [`docs/COMO_COMPROBAR_TESTING.md`](../COMO_COMPROBAR_TESTING.md)).
