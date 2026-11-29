# Scripts de base de datos — `rrhh_andina`

PostgreSQL **16+**. Ejecutar desde **pgAdmin** (Query Tool) con **Auto commit** activo.

## Install limpio (rúbrica)

1. Detén el backend (`mvn spring-boot:run`) si está corriendo.
2. En pgAdmin: clic derecho en `rrhh_andina` → **Delete/Drop** (si existe).
3. Query Tool sobre la base **`postgres`** → ejecuta `00_create_database.sql`.
4. Query Tool sobre **`rrhh_andina`** → ejecuta en orden:
   - `schema.sql` (DDL: tipos, tablas, índices, funciones, vistas)
   - `data.sql` (datos de prueba / semilla)
5. Alternativa de un solo archivo: `01_install.sql` (equivale a `schema.sql` + `data.sql`).
6. Opcional para vaciar trámites sin reinstalar: `02_reset.sql`.

| # | Archivo | Conexión | Qué hace |
|---|---|---|---|
| 0 | `00_create_database.sql` | `postgres` | Crea la base `rrhh_andina` |
| 1 | `schema.sql` | `rrhh_andina` | Esquema completo (sin datos) |
| 2 | `data.sql` | `rrhh_andina` | Catálogos, menú, cuentas y flujos demo |
| — | `01_install.sql` | `rrhh_andina` | Atajo: schema + data en un solo script |
| 3 | `02_reset.sql` | `rrhh_andina` | Limpia trámites y deja las cuentas demo |

## Cuentas demo

Contraseña: **`Andina2026`**

| Usuario | Rol |
|---------|-----|
| `jesus.mechan` | ADMIN |
| `maria.vargas` | GERENCIA |
| `carla.reyes` | RRHH |
| `jesus.pantoja` | JEFE |
| `juan.espinoza` | EMPLEADO |

## Backups

Ver [`scripts/`](scripts/) (`backup_postgresql.ps1` / `.sh`).

## Notas

- `schema.sql` / `01_install.sql` hacen `DROP SCHEMA public CASCADE` y recrean el esquema.
- Detalle del modelo: [`docs/BASE_DE_DATOS.md`](../docs/BASE_DE_DATOS.md).
- MER: [`docs/MER.md`](../docs/MER.md).
