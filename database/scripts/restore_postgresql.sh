#!/usr/bin/env bash
# Restaura un dump (-Fc) en una BD de prueba para verificar que el backup es recuperable.
# Uso: DB_PASSWORD=*** ./restore_postgresql.sh backups/diario/rrhh_andina_YYYYMMDD_HHMMSS.dump [rrhh_andina_restore]
set -euo pipefail

DUMP="${1:?Indique el archivo .dump}"
TARGET="${2:-rrhh_andina_restore}"
DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-5432}"
DB_USER="${DB_USERNAME:-postgres}"
export PGPASSWORD="${DB_PASSWORD:?Defina DB_PASSWORD en el entorno}"

dropdb   -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" --if-exists "$TARGET"
createdb -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" "$TARGET"
pg_restore -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$TARGET" --no-owner "$DUMP"

# Comprobación mínima: nº de tablas y de usuarios
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$TARGET" -tAc \
  "SELECT 'tablas=' || count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE'"
psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$TARGET" -tAc "SELECT 'usuarios=' || count(*) FROM usuario"
echo "Restauración verificada en la BD '$TARGET'."
