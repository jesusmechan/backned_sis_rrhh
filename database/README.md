# Scripts de base de datos — `rrhh_andina`

PostgreSQL **16+**. Ejecutar desde **pgAdmin** (Query Tool) con **Auto commit** activo.

## Install limpio

1. Detén el backend (`mvn spring-boot:run`) si está corriendo.
2. En pgAdmin: clic derecho en `rrhh_andina` → **Delete/Drop** (si existe).
3. Query Tool sobre la base **`postgres`** → ejecuta `00_create_database.sql`.
4. Query Tool sobre **`rrhh_andina`** → ejecuta en orden:
   1. `01_schema.sql` — DDL (tipos, tablas, índices, funciones, vistas)
   2. `02_data.sql` — catálogos, menú, cuentas demo y flujos

Para volver a empezar sin borrar la BD: vuelve a ejecutar `01_schema.sql` + `02_data.sql` (`01` hace `DROP SCHEMA public CASCADE`).

| # | Archivo | Conexión | Qué hace |
|---|---|---|---|
| 0 | `00_create_database.sql` | `postgres` | Crea la base `rrhh_andina` |
| 1 | `01_schema.sql` | `rrhh_andina` | Esquema completo (sin datos) |
| 2 | `02_data.sql` | `rrhh_andina` | Semilla demo |

## Cuentas demo

Contraseña: **`Andina2026`**

| Usuario | Rol |
|---------|-----|
| `jesus.mechan` | ADMIN |
| `maria.vargas` | GERENCIA |
| `carla.reyes` | RRHH |
| `jesus.pantoja` | JEFE |
| `isabel.pinedo` | EMPLEADO |

## Backups

Ver [`scripts/`](scripts/) (`backup_postgresql.ps1` / `.sh`).

## Notas

- Origen de verdad del modelo: `01_schema.sql` + `02_data.sql`.
- Detalle del modelo: [`docs/BASE_DE_DATOS.md`](../docs/BASE_DE_DATOS.md).
- MER: [`docs/MER.md`](../docs/MER.md).
