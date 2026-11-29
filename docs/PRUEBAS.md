# Cuentas y recorrido de prueba

Contraseña de **todos**: `Andina2026`

La base queda sin solicitudes ni historial. Se conservan menú, roles, horarios, tipos de permiso y la configuración de flujos. Cada cuenta vuelve a tener marcaciones de lunes a viernes desde el **2026-08-03** hasta hoy (ingreso y salida según su jornada; sin sábados ni domingo).

Si la base quedó inconsistente, reinstala con `01_schema.sql` + `02_data.sql` sobre `rrhh_andina` (pgAdmin → F5). Al levantar la API, el parche de `resources/db` solo completa detalles idempotentes si faltan.

## Cuentas

| Usuario | Rol | Persona | Código | Para qué |
|---|---|---|---|---|
| `isabel.pinedo` | EMPLEADO | Isabel Pinedo | AND-003 | Inicia permisos, horas extras y marcación. |
| `jesus.pantoja` | JEFE | Jesús Pantoja Pantoja | AND-002 | Jefe inmediato de Isabel. Primer paso de casi todos los circuitos. |
| `carla.reyes` | RRHH | Carla Reyes Huamán | AND-004 | Validación de descanso médico, duelo, capacitación, vacaciones y horas extras. |
| `jesus.mechan` | ADMIN | Jesús Mechan Gonzales | AND-001 | Sistema. En la demo también cierra los pasos de **Gerencia** (es el Gerente General). |

El primer paso **no** usa un rol “Jefe inmediato”: se resuelve con `empleado.id_jefe_inmediato`.

## Organigrama

```
Jesús Mechan (jesus.mechan)
├── Jesús Pantoja (jesus.pantoja) ── Isabel Pinedo (isabel.pinedo)
└── Carla Reyes (carla.reyes)
```

Si Pantoja pide un permiso, el primer paso llega a Mechan. Si Carla pide un permiso, también.

Horarios:

- Mechan: jornada gerencial 09:00–18:30
- Los demás: jornada administrativa 09:00–18:00

## Cómo recorrer un flujo completo

Frontend: http://localhost:5173  
Cierra sesión al cambiar de usuario (icono de salir).

### Camino corto (1 paso) — permiso particular

1. Entra con `isabel.pinedo`.
2. **Permisos → Nueva solicitud**. Tipo **Permiso particular**, fechas de un día hábil, motivo de al menos 5 caracteres. Registrar.
3. En el detalle debe verse el circuito con el paso 1 **EN CURSO** asignado al jefe.
4. Cierra sesión. Entra con `jesus.pantoja`.
5. **Bandeja → Revisar** esa solicitud. Aprobar (o rechazar; el rechazo cierra el flujo).
6. Tras aprobar, el ítem sale de **Por atender** y queda en **En seguimiento** (solo lectura). Isabel también la ve ahí desde **Bandeja**.
7. Vuelve a entrar con `isabel.pinedo` y abre el detalle: estado **APROBADO** (o **RECHAZADO**).

### Descanso médico (BPMN) — adjunto + RR. HH.

1. `isabel.pinedo` registra **Descanso médico** (`SALUD`) con fechas cuyo fin sea reciente (plazo 72 h desde la reincorporación).
2. Completa el paso 1 en **Bandeja**: adjunta certificado médico o CITT y marca completar.
3. Entra con `carla.reyes`. En **Bandeja** aparece «Verificar validez y plazo (72h)». Aprobar (o devolver al paso de carga).
4. El flujo termina en **APROBADO**. Se notifica al trabajador y a su jefe (`jesus.pantoja`); el jefe **no** aprueba.
5. Si el rango supera 20 días, el detalle muestra el aviso de canje CITT (informativo).

### Camino de 2 pasos — horas extras

1. `isabel.pinedo` registra **Horas extras**.
2. `jesus.pantoja` aprueba el paso 1 en **Bandeja**.
3. La solicitud sigue **PENDIENTE**. El paso 2 queda **EN CURSO** para el perfil **RRHH**.
4. Entra con `carla.reyes`. En **Bandeja** aparece el paso de validación. Aprobar.
5. El flujo termina en **APROBADO**.

### Camino de 3 pasos — vacaciones

1. `isabel.pinedo` registra **Vacaciones**.
2. `jesus.pantoja` aprueba el paso 1.
3. `carla.reyes` aprueba el paso 2 (RR. HH.).
4. `jesus.mechan` aprueba el paso 3 (Gerencia).
5. Estado final **APROBADO**.

### Comisión de servicios

1. `isabel.pinedo` registra **Comisión de servicios**.
2. `jesus.pantoja` aprueba el paso 1.
3. El paso 2 es perfil **GERENCIA**: lo cierra `jesus.mechan`.

## Marcación

- El seed deja historial hábil desde el **3 de agosto de 2026** hasta la fecha en que se ejecutó el script (hora Lima).
- Entra con `isabel.pinedo` o `jesus.pantoja` en **Marcar** para el día de hoy si aún no hay salida.
- Sábado y domingo la marcación está deshabilitada (zona `America/Lima`).
- Un **INGRESO** y una **SALIDA** por día, origen WEB.
- `jesus.mechan` y `carla.reyes` ven el conjunto en **Asistencia** y **Personal**.

## Qué se conservó

- Áreas, cargos, horarios laborales, tipos de permiso, parámetros
- Roles, permisos funcionales y menú por perfil
- Circuitos en **Flujos** (`CFG-PERMISO-*` y `CFG-HEXTRA`)

No hay mantenedor de horarios en pantalla: se eligen al editar un empleado en **Personal**. Los dos horarios del catálogo siguen disponibles.
