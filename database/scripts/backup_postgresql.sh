#!/usr/bin/env bash
# Backup lógico de la BD rrhh_andina (PostgreSQL) con rotación 7 diarios + 4 semanales + 3 mensuales.
#
# Uso:    ./backup_postgresql.sh
# Cron:   0 2 * * * DB_PASSWORD=*** /opt/rrhh/database/scripts/backup_postgresql.sh >> /var/log/rrhh-backup.log 2>&1
# Nunca versionar los dumps (*.dump está en .gitignore).
set -euo pipefail

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-rrhh_andina}"
DB_USER="${DB_USERNAME:-postgres}"
BACKUP_DIR="${BACKUP_DIR:-./backups}"
export PGPASSWORD="${DB_PASSWORD:?Defina DB_PASSWORD en el entorno}"

mkdir -p "$BACKUP_DIR"/{diario,semanal,mensual}
STAMP="$(date +%Y%m%d_%H%M%S)"
ARCHIVO="$BACKUP_DIR/diario/${DB_NAME}_${STAMP}.dump"

echo "[$(date -Is)] Iniciando backup de ${DB_NAME}..."
pg_dump -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -Fc --no-owner "$DB_NAME" -f "$ARCHIVO"

# Verificación: el dump debe poder listarse (integridad básica)
pg_restore --list "$ARCHIVO" > /dev/null
echo "[$(date -Is)] Backup OK: $ARCHIVO ($(du -h "$ARCHIVO" | cut -f1))"

# Copias semanales (domingo) y mensuales (día 1)
[ "$(date +%u)" = "7" ]  && cp "$ARCHIVO" "$BACKUP_DIR/semanal/"
[ "$(date +%d)" = "01" ] && cp "$ARCHIVO" "$BACKUP_DIR/mensual/"

# Retención 7 + 4 + 3
ls -1t "$BACKUP_DIR"/diario/*.dump  2>/dev/null | tail -n +8 | xargs -r rm -f
ls -1t "$BACKUP_DIR"/semanal/*.dump 2>/dev/null | tail -n +5 | xargs -r rm -f
ls -1t "$BACKUP_DIR"/mensual/*.dump 2>/dev/null | tail -n +4 | xargs -r rm -f
echo "[$(date -Is)] Rotación aplicada (7 diarios / 4 semanales / 3 mensuales)."
