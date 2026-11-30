<#
  Backup lógico de la BD rrhh_andina (PostgreSQL) en Windows.
  Retención: 7 diarios + 4 semanales + 3 mensuales.

  Uso:
    $env:DB_PASSWORD = '***'
    .\backup_postgresql.ps1

  Programar con el Programador de tareas (diario 02:00):
    schtasks /Create /SC DAILY /ST 02:00 /TN "RRHH Backup" `
      /TR "powershell -ExecutionPolicy Bypass -File D:\backned_sis_rrhh\database\scripts\backup_postgresql.ps1"

  No versionar los dumps (*.dump está en .gitignore).
#>
$ErrorActionPreference = 'Stop'

$DbHost    = if ($env:DB_HOST)     { $env:DB_HOST }     else { '127.0.0.1' }
$DbPort    = if ($env:DB_PORT)     { $env:DB_PORT }     else { '5432' }
$DbName    = if ($env:DB_NAME)     { $env:DB_NAME }     else { 'rrhh_andina' }
$DbUser    = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { 'postgres' }
$BackupDir = if ($env:BACKUP_DIR)  { $env:BACKUP_DIR }  else { Join-Path $PSScriptRoot 'backups' }
if (-not $env:DB_PASSWORD) { throw 'Defina la variable de entorno DB_PASSWORD' }
$env:PGPASSWORD = $env:DB_PASSWORD

foreach ($d in 'diario','semanal','mensual') { New-Item -ItemType Directory -Force -Path (Join-Path $BackupDir $d) | Out-Null }
$stamp   = Get-Date -Format 'yyyyMMdd_HHmmss'
$archivo = Join-Path $BackupDir "diario\${DbName}_$stamp.dump"

Write-Host "[$(Get-Date -Format s)] Iniciando backup de $DbName..."
& pg_dump -h $DbHost -p $DbPort -U $DbUser -Fc --no-owner $DbName -f $archivo
if ($LASTEXITCODE -ne 0) { throw "pg_dump falló (código $LASTEXITCODE)" }

# Verificación de integridad básica
& pg_restore --list $archivo | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'El dump generado no es válido' }
Write-Host ("[{0}] Backup OK: {1} ({2:N1} KB)" -f (Get-Date -Format s), $archivo, ((Get-Item $archivo).Length / 1KB))

if ((Get-Date).DayOfWeek -eq 'Sunday') { Copy-Item $archivo (Join-Path $BackupDir 'semanal') }
if ((Get-Date).Day -eq 1)              { Copy-Item $archivo (Join-Path $BackupDir 'mensual') }

# Retención 7 + 4 + 3
function Rotar($carpeta, $max) {
    Get-ChildItem (Join-Path $BackupDir $carpeta) -Filter *.dump |
        Sort-Object LastWriteTime -Descending | Select-Object -Skip $max | Remove-Item -Force
}
Rotar 'diario' 7; Rotar 'semanal' 4; Rotar 'mensual' 3
Write-Host 'Rotación aplicada (7 diarios / 4 semanales / 3 mensuales).'
