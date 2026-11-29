# Base de datos — rrhh_andina

PostgreSQL 16+. Los scripts viven en `database/` y se ejecutan desde **pgAdmin**, no desde `psql` con `\i` o `\c`.

## Orden de ejecución

**Install limpio** (borrar la BD y empezar de cero): Drop de `rrhh_andina` → `00` → `01` → `02`. Ver `database/README.md`.

| # | Archivo | Dónde | Qué hace |
|---|---|---|---|
| 0 | `00_create_database.sql` | Query Tool sobre **postgres** | Crea `rrhh_andina` |
| 1 | `01_schema.sql` | Query Tool sobre **rrhh_andina** | DDL completo (tipos, tablas, triggers, vistas) |
| 2 | `02_data.sql` | Misma conexión | Catálogos, menú, cuentas demo y flujos |

En el Query Tool del `00`, dejar **Auto commit** activo. `CREATE DATABASE` no puede ir dentro de una transacción.

`01_schema.sql` empieza con `DROP SCHEMA public CASCADE`. Se puede repetir sobre `rrhh_andina` (junto con `02_data.sql`) sin tocar otras bases.

## Modelo de aprobación

La solicitud **no** guarda al aprobador. El circuito se arma así:

1. `configuracion_aprobacion` — cabecera por tipo de trámite (descanso médico, vacaciones, horas extras, …).
2. `configuracion_aprobacion_detalle` — pasos configurados.
3. `solicitud_paso_aprobacion` — instancia real de cada solicitud.

`empleado.id_jefe_inmediato` es el **organigrama** (lista de adyacencia). La API `/api/organigrama` arma el árbol, la vista por área y las operaciones de reasignar / promover / cesar. El mismo campo alimenta los flujos cuando el paso es `JEFE_INMEDIATO`.

Jerarquía demo:

```
Gerente General (AND-001)
  └─ Subgerente General (AND-005)
        ├─ Jefe de Contabilidad (AND-002)
        │     └─ Asistente Contable (AND-003)
        └─ Jefe de RR. HH. (AND-004)
```

Niveles inferidos por nombre de `cargo`: `Gerente General`, `Subgerente General`, cargos que empiezan con `Jefe ` (jefes de área), resto = colaborador.

```
Empleado registra permiso / hora extra
        │
        ▼
Trigger crea los pasos (el 1 queda EN_CURSO, el resto PENDIENTE)
        │
        ▼
Aprobador atiende su paso (API: /api/pasos/{id}/aprobar|rechazar)
        │
        ├─ Aprobar → el siguiente paso pasa a EN_CURSO
        │            (si era el último, la solicitud queda APROBADO)
        └─ Rechazar → solicitud RECHAZADO y pasos restantes OMITIDO
```

### Tipo de aprobador

| Tipo | Quién atiende |
|---|---|
| `JEFE_INMEDIATO` | Jefe del solicitante (`empleado.id_jefe_inmediato`) |
| `ROL` | Cualquier usuario activo con ese rol (p. ej. RRHH) |
| `USUARIO` | Un usuario concreto |
| `SOLICITANTE` | El dueño de la solicitud (p. ej. para adjuntar evidencia) |

Cada paso puede marcar `requiere_adjunto = TRUE`: no se puede aprobar sin al menos un archivo en `solicitud_adjunto`.

### Flujos seed

| Código | Trámite | Pasos |
|---|---|---|
| `CFG-PERMISO-DEFAULT` | Fallback | Jefe |
| `CFG-PERMISO-PARTICULAR` | Particular | Jefe |
| `CFG-PERMISO-SALUD` | Descanso médico | Adjuntar certificado/CITT (`SOLICITANTE`) → Validar validez y plazo 72h (`RRHH`, puede devolver). El jefe solo se notifica al cierre. |
| `CFG-PERMISO-VACACIONES` | Vacaciones | Jefe → RRHH → GERENCIA |
| `CFG-PERMISO-CAPACITACION` | Capacitación | Jefe → RRHH |
| `CFG-PERMISO-COMISION` | Comisión | Jefe → GERENCIA |
| `CFG-PERMISO-DUELO` | Duelo | Jefe → Adjuntar sustento (`SOLICITANTE`) → RRHH |
| `CFG-HEXTRA` | Horas extras | Jefe → RRHH |

## Tablas principales

**Organización y personal**

- `area`, `cargo`, `horario_laboral`
- `empleado` (código `AND-xxx`, jefe inmediato, estado)
- `contrato` (modalidad, horario, remuneración básica)
- `carga_masiva`, `carga_masiva_detalle`

**Seguridad**

- `rol`, `permiso_funcional`, `rol_permiso`
- `usuario`
- `refresh_token`

**Trámites**

- `tipo_permiso` (`requiere_sustento`, `es_vacaciones`, `justifica_asistencia`)
- `configuracion_aprobacion`, `configuracion_aprobacion_detalle` (`requiere_adjunto`)
- `solicitud_permiso`, `solicitud_hora_extra`
- `solicitud_adjunto` (metadatos de evidencia; binario en disco local o AWS S3 vía `storage_key`)
- Diagrama de descanso médico: [`docs/diagrams/rrhh-descanso-medico.workflow.html`](diagrams/rrhh-descanso-medico.workflow.html)
- Parámetros: `descanso_medico_plazo_horas` (72), `descanso_medico_dias_canje_citt` (20)

**Planilla, contabilidad, desempeño y reclutamiento**

- `planilla`, `planilla_detalle`
- `cuenta_contable`, `asiento_contable`, `asiento_linea`
- `evaluacion_desempeno`
- `convocatoria`, `postulacion`
- `solicitud_paso_aprobacion`
- `historial_solicitud`

**Operación**

- `marcacion`
- `reporte_generado`
- `auditoria`
- `parametro_sistema`

Hibernate usa `ddl-auto: none`. El esquema lo mantienen solo los scripts SQL.

## Vistas útiles

| Vista | Uso |
|---|---|
| `v_bandeja_aprobacion` | Pasos pendientes de atender |
| `v_pasos_solicitud` | Historial de pasos por solicitud |
| `v_reporte_*` | Insumo de reportes |

## Usuarios de prueba

Contraseña de todos: **Andina2026**. Guía: [PRUEBAS.md](PRUEBAS.md).

| Código | Usuario | Rol | Área |
|---|---|---|---|
| AND-001 | `jesus.mechan` | ADMIN | Gerencia |
| AND-002 | `jesus.pantoja` | JEFE | Contabilidad |
| AND-003 | `isabel.pinedo` | EMPLEADO | Contabilidad |
| AND-004 | `carla.reyes` | RRHH | Recursos Humanos |

Para dejar la base en este estado (sin solicitudes, con marcaciones hábiles desde el 2026-08-03): vuelve a ejecutar `01_schema.sql` + `02_data.sql`.

## Conexión de la API

La aplicación lee `backend/.env`:

```
DB_URL=jdbc:postgresql://127.0.0.1:5432/rrhh_andina
DB_USERNAME=postgres
DB_PASSWORD=root
```

Usar `127.0.0.1` (IPv4). En esta máquina el puerto 5432 de IPv6 puede estar ocupado por Docker (`rrhh_andina_db`, usuario `rrhh_admin`), distinto de PostgreSQL de Windows / pgAdmin.
