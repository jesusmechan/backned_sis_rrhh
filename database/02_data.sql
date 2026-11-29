-- =============================================================================
-- 02 — Datos de prueba / semilla de rrhh_andina
-- PostgreSQL 16+. Requiere haber ejecutado 01_schema.sql primero.
-- Contraseña de cuentas demo: Andina2026
-- =============================================================================

-- Datos iniciales (catálogos, menú, cuentas demo, flujos)


INSERT INTO area (nombre, descripcion) VALUES
    ('Gerencia', 'Dirección general de la consultora'),
    ('Recursos Humanos', 'Administración del personal y procesos internos'),
    ('Contabilidad', 'Servicios contables a clientes'),
    ('Tributario', 'Asesoría tributaria y cumplimiento fiscal'),
    ('Administración', 'Soporte administrativo y operaciones internas');

INSERT INTO cargo (nombre, descripcion) VALUES
    ('Gerente General', 'Representante legal y sponsor de la organización'),
    ('Subgerente General', 'Segunda línea de dirección; coordina a los jefes de área'),
    ('Jefe de Recursos Humanos', 'Responsable de la gestión del personal'),
    ('Jefe de Contabilidad', 'Responsable del área contable'),
    ('Jefe de Tributario', 'Responsable del área tributaria'),
    ('Jefe de Administración', 'Responsable del área administrativa'),
    ('Contador', 'Ejecución de labores contables'),
    ('Analista Contable', 'Análisis y registro de operaciones contables'),
    ('Asistente Contable', 'Apoyo operativo del área contable'),
    ('Analista Tributario', 'Análisis de obligaciones tributarias'),
    ('Asistente Tributario', 'Apoyo operativo del área tributaria'),
    ('Asistente Administrativo', 'Soporte administrativo interno'),
    ('Asistente de Recepción', 'Atención y apoyo operativo general'),
    ('Asistente de Recursos Humanos', 'Apoyo operativo de RR. HH.');

INSERT INTO horario_laboral (nombre, hora_ingreso, hora_salida, minutos_refrigerio) VALUES
    ('Jornada administrativa', '09:00', '18:00', 60),
    ('Jornada gerencial', '09:00', '18:30', 60),
    ('Jornada de prácticas', '09:00', '14:00', 0);

INSERT INTO tipo_permiso (codigo, nombre, requiere_sustento, es_vacaciones, justifica_asistencia) VALUES
    ('PARTICULAR', 'Permiso particular', FALSE, FALSE, FALSE),
    ('SALUD', 'Descanso médico', TRUE, FALSE, TRUE),
    ('COMISION', 'Comisión de servicios', FALSE, FALSE, FALSE),
    ('CAPACITACION', 'Capacitación', FALSE, FALSE, FALSE),
    ('DUELO', 'Permiso por duelo', TRUE, FALSE, FALSE),
    ('VACACIONES', 'Vacaciones', FALSE, TRUE, TRUE);

INSERT INTO parametro_sistema (clave, valor, descripcion, ambito) VALUES
    -- Empresa, marca y formato regional (visibles en el login)
    ('app_nombre', 'Sistema RR. HH.', 'Nombre de la aplicación (título, login)', 'PUBLICO'),
    ('empresa_razon_social', 'Consultora Contable Andina S.A.C.', 'Razón social de la empresa', 'PUBLICO'),
    ('empresa_nombre_comercial', 'Consultora Andina', 'Nombre corto para cabeceras y pies de página', 'PUBLICO'),
    ('empresa_siglas', 'CA', 'Siglas del logotipo', 'PUBLICO'),
    ('empresa_ruc', '20601234567', 'RUC de la empresa', 'PUBLICO'),
    ('empresa_direccion', 'Av. Javier Prado 1200, San Isidro, Lima', 'Dirección fiscal', 'PUBLICO'),
    ('zona_horaria', 'America/Lima', 'Zona horaria oficial de las marcaciones', 'PUBLICO'),
    ('locale', 'es-PE', 'Idioma y formato regional (fechas, números)', 'PUBLICO'),
    ('moneda_codigo', 'PEN', 'Código ISO de la moneda', 'PUBLICO'),
    ('moneda_simbolo', 'S/', 'Símbolo de la moneda', 'PUBLICO'),
    ('formato_fecha', 'dd/MM/yyyy', 'Formato de fecha de documentos (patrón Java)', 'PUBLICO'),
    ('empresa_dominio_correo', 'andina.pe', 'Dominio del correo institucional', 'SESION'),
    ('moneda_nombre', 'SOLES', 'Nombre de la moneda en letras (boleta)', 'SESION'),
    ('moneda_nombre_singular', 'SOL', 'Nombre de la moneda en singular (boleta)', 'SESION'),
    ('boleta_nota_pie', 'Documento interno del sistema de RR. HH. No sustituye la boleta electrónica SUNAT si el empleador debe emitirla.', 'Nota al pie de la boleta de pago', 'SESION'),
    -- Valores de respaldo (la vigencia por fecha está en parametro_vigencia)
    ('rmv', '1130', 'RMV de respaldo si no hay vigencia aplicable', 'SESION'),
    ('uit', '5500', 'UIT de respaldo si no hay vigencia aplicable', 'SESION'),
    ('ram', '12672.65', 'RAM de respaldo si no hay vigencia aplicable', 'SESION'),
    -- Planilla
    ('dias_mes_computable', '30', 'Días del mes laboral para prorrateo y ausencias', 'SESION'),
    ('meses_semestre', '6', 'Meses de un semestre (gratificación y CTS)', 'SESION'),
    ('meses_anio', '12', 'Meses del año (CTS y retención anual)', 'SESION'),
    ('meses_proyeccion_quinta', '14', 'Remuneraciones proyectadas al año para 5ta categoría', 'SESION'),
    ('uit_deduccion_quinta', '7', 'UIT deducibles de la renta anual de 5ta categoría', 'SESION'),
    ('subvencion_practicante_minima', '1025', 'Subvención del practicante cuando el contrato no indica monto', 'SESION'),
    ('remuneracion_maxima', '99999', 'Tope de remuneración que se puede registrar en un contrato', 'SESION'),
    ('horas_mensuales_base', '240', 'Horas mensuales para valorizar la hora ordinaria', 'SESION'),
    ('tasa_essalud', '0.09', 'Aporte EsSalud del empleador (Ley 26790)', 'SESION'),
    ('tasa_onp', '0.13', 'Descuento ONP del trabajador (D. Ley 19990)', 'SESION'),
    ('tasa_asignacion_familiar', '0.10', 'Asignación familiar = tasa × RMV (Ley 25129)', 'SESION'),
    ('horas_extra_tramo1', '2', 'Horas del primer tramo de sobretasa', 'SESION'),
    ('tasa_hora_extra_tramo1', '1.25', 'Multiplicador de las primeras horas extras (D. Leg. 854)', 'SESION'),
    ('tasa_hora_extra_tramo2', '1.35', 'Multiplicador de las horas extras restantes (D. Leg. 854)', 'SESION'),
    ('tasa_afp_aporte', '0.10', 'Aporte obligatorio al fondo AFP', 'SESION'),
    ('tasa_afp_seguro', '0.0137', 'Prima de seguro previsional AFP (tope RAM)', 'SESION'),
    -- Códigos correlativos
    ('codigo_empleado_prefijo', 'AND', 'Prefijo del código de trabajador', 'SESION'),
    ('codigo_empleado_digitos', '3', 'Dígitos del correlativo del código de trabajador', 'SESION'),
    ('codigo_contrato_prefijo', 'CTR', 'Prefijo del código de contrato', 'SESION'),
    ('codigo_convocatoria_prefijo', 'CONV', 'Prefijo del código de convocatoria', 'SESION'),
    ('codigo_asiento_prefijo', 'ASI', 'Prefijo del código de asiento contable', 'SESION'),
    ('codigo_boleta_prefijo', 'AND', 'Prefijo del número de boleta', 'SESION'),
    ('codigo_correlativo_digitos', '3', 'Dígitos de los correlativos de contrato y convocatoria', 'SESION'),
    -- Límites operativos
    ('max_horas_extras_diarias', '4', 'Máximo de horas extras por día', 'SESION'),
    ('max_horas_extras_semanales', '12', 'Máximo de horas extras por semana', 'SESION'),
    ('hora_extra_min_solicitud', '0.5', 'Horas mínimas por solicitud de horas extras', 'SESION'),
    ('hora_extra_max_solicitud', '8', 'Horas máximas por solicitud de horas extras', 'SESION'),
    ('hora_extra_fraccion', '0.5', 'Fracción de redondeo de horas extras', 'SESION'),
    ('dias_laborables', '1,2,3,4,5', 'Días laborables ISO (1 = lunes … 7 = domingo) para marcar asistencia', 'SESION'),
    ('minutos_tolerancia_tardanza', '30', 'Minutos de tolerancia sobre la hora de ingreso del horario', 'SESION'),
    ('dias_vacaciones_mensuales', '1.5', 'Días de vacaciones que se acumulan por mes completo', 'SESION'),
    ('motivo_min_caracteres', '5', 'Caracteres mínimos del motivo de una solicitud', 'SESION'),
    ('comentario_rechazo_min_caracteres', '3', 'Caracteres mínimos del comentario al rechazar', 'SESION'),
    ('password_min_longitud', '6', 'Longitud mínima de contraseña', 'SESION'),
    ('password_inicial', 'Andina2026', 'Contraseña inicial de cuentas nuevas', 'PRIVADO'),
    ('rol_por_defecto', 'EMPLEADO', 'Código del perfil sugerido al crear una cuenta', 'SESION'),
    ('evaluacion_escala_min', '1', 'Puntaje mínimo por criterio de desempeño', 'SESION'),
    ('evaluacion_escala_max', '5', 'Puntaje máximo por criterio de desempeño', 'SESION'),
    ('postulante_puntaje_max', '100', 'Puntaje máximo de un postulante', 'SESION'),
    ('horario_refrigerio_defecto', '60', 'Minutos de refrigerio sugeridos para un horario nuevo', 'SESION'),
    ('horario_refrigerio_max', '180', 'Máximo de minutos de refrigerio en un horario', 'SESION'),
    ('asistencia_dias_historial', '15', 'Días de historial de asistencia cuando no se indica rango', 'SESION'),
    ('notificaciones_limite', '40', 'Notificaciones que se muestran por usuario', 'SESION'),
    -- Descanso médico (BPMN: plazo 72h desde reincorporación; canje CITT > 20 días)
    ('descanso_medico_plazo_horas', '72', 'Horas desde la reincorporación (día siguiente a fecha_fin) para registrar el sustento', 'SESION'),
    ('descanso_medico_dias_canje_citt', '20', 'Días de descanso a partir de los cuales aplica canje de certificado particular por CITT ante EsSalud', 'SESION');

INSERT INTO parametro_vigencia (clave, valor, vigente_desde, descripcion) VALUES
    ('rmv', '1130', DATE '2025-01-01', 'RMV (DS 006-2024-TR)'),
    ('rmv', '1230', DATE '2026-10-01', 'RMV primer tramo (DS 015-2026-TR)'),
    ('rmv', '1300', DATE '2027-01-01', 'RMV segundo tramo previsto (DS 015-2026-TR)'),
    ('uit', '5350', DATE '2025-01-01', 'UIT 2025'),
    ('uit', '5500', DATE '2026-01-01', 'UIT 2026 (DS 301-2025-EF)'),
    ('ram', '12209.11', DATE '2026-01-01', 'RAM ene-mar 2026 (SBS)'),
    ('ram', '12672.65', DATE '2026-04-01', 'RAM desde abr 2026 (SBS)');

INSERT INTO afp (codigo, nombre, tasa_comision, orden) VALUES
    ('HABITAT', 'AFP Habitat', 0.0147, 10),
    ('INTEGRA', 'AFP Integra', 0.0155, 20),
    ('PRIMA', 'AFP Prima', 0.0160, 30),
    ('PROFUTURO', 'AFP Profuturo', 0.0169, 40);

INSERT INTO regimen_laboral (codigo, nombre, descripcion, factor_gratificacion, factor_cts, aplica_essalud, por_defecto, orden) VALUES
    ('GENERAL', 'Régimen general', 'D. Leg. 728: gratificación y CTS completas, EsSalud 9 %', 1, 1, TRUE, TRUE, 10),
    ('MYPE_PEQUENA', 'Pequeña empresa', 'Ley 32353: media gratificación, medio CTS, EsSalud 9 %', 0.5, 0.5, TRUE, FALSE, 20),
    ('MYPE_MICRO', 'Microempresa', 'Ley 32353: sin gratificación ni CTS, SIS en lugar de EsSalud', 0, 0, FALSE, FALSE, 30);

INSERT INTO tramo_renta_quinta (orden, hasta_uit, tasa) VALUES
    (10, 5, 0.08),
    (20, 20, 0.14),
    (30, 35, 0.17),
    (40, 45, 0.20),
    (50, NULL, 0.30);

INSERT INTO catalogo_tipo (codigo, nombre, extensible) VALUES
    ('TIPO_DOCUMENTO', 'Tipo de documento', FALSE),
    ('SEXO', 'Sexo', FALSE),
    ('TIPO_CONTRATO', 'Tipo de contrato', FALSE),
    ('ESTADO_EMPLEADO', 'Estado del trabajador', FALSE),
    ('MODALIDAD_CONTRATO', 'Modalidad de contrato', FALSE),
    ('REGIMEN_PENSIONARIO', 'Régimen pensionario', FALSE),
    ('ESTADO_CONTRATO', 'Estado del contrato', FALSE),
    ('ESTADO_SOLICITUD', 'Estado de solicitud', FALSE),
    ('ESTADO_PASO', 'Estado del paso de aprobación', FALSE),
    ('TIPO_MARCACION', 'Tipo de marcación', FALSE),
    ('ORIGEN_MARCACION', 'Origen de marcación', FALSE),
    ('ESTADO_PLANILLA', 'Estado de planilla', FALSE),
    ('ESTADO_ASIENTO', 'Estado de asiento', FALSE),
    ('ESTADO_EVALUACION', 'Estado de evaluación', FALSE),
    ('ESTADO_CONVOCATORIA', 'Estado de convocatoria', FALSE),
    ('ESTADO_POSTULACION', 'Estado de postulación', FALSE),
    ('TIPO_ORIGEN_FLUJO', 'Trámite del flujo', FALSE),
    ('TIPO_APROBADOR', 'Tipo de aprobador', FALSE),
    ('TIPO_ACTIVIDAD', 'Tipo de actividad', FALSE),
    ('ACCION_NO_CONFORME', 'Acción si no conforme', FALSE),
    ('TIPO_REPORTE', 'Tipo de reporte', FALSE),
    ('TIPO_NOTIFICACION', 'Tipo de notificación', FALSE),
    ('USO_CUENTA', 'Uso de cuenta en el asiento de planilla', FALSE),
    ('NATURALEZA_CUENTA', 'Naturaleza de cuenta', TRUE),
    ('GRUPO_MENU', 'Grupo de menú', TRUE),
    ('CRITERIO_EVALUACION', 'Criterio de evaluación de desempeño', FALSE),
    ('ESTADO_REGISTRO', 'Estado de registro', FALSE),
    ('SUSTENTO', 'Sustento de permiso', FALSE);

INSERT INTO catalogo_valor (tipo, codigo, nombre, tono, orden, por_defecto, regla, mensaje_regla) VALUES
    ('TIPO_DOCUMENTO', 'DNI', 'DNI', NULL, 10, TRUE, '^[0-9]{8}$', 'El DNI debe tener 8 dígitos'),
    ('TIPO_DOCUMENTO', 'CE', 'Carné de extranjería', NULL, 20, FALSE, '^[A-Z0-9]{8,12}$', 'El carné debe tener entre 8 y 12 caracteres'),
    ('TIPO_DOCUMENTO', 'PASAPORTE', 'Pasaporte', NULL, 30, FALSE, '^[A-Z0-9]{8,12}$', 'El pasaporte debe tener entre 8 y 12 caracteres'),
    ('SEXO', 'M', 'Masculino', NULL, 10, FALSE, NULL, NULL),
    ('SEXO', 'F', 'Femenino', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_CONTRATO', 'PLANILLA', 'Planilla', NULL, 10, TRUE, NULL, NULL),
    ('TIPO_CONTRATO', 'RECIBO_HONORARIOS', 'Recibo por honorarios', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_CONTRATO', 'PRACTICAS', 'Prácticas', NULL, 30, FALSE, NULL, NULL),
    ('ESTADO_EMPLEADO', 'ACTIVO', 'Activo', 'ok', 10, TRUE, NULL, NULL),
    ('ESTADO_EMPLEADO', 'INACTIVO', 'Inactivo', 'danger', 20, FALSE, NULL, NULL),
    ('ESTADO_EMPLEADO', 'CESADO', 'Cesado', 'danger', 30, FALSE, NULL, NULL),
    ('MODALIDAD_CONTRATO', 'COLABORADOR', 'Colaborador', NULL, 10, TRUE, NULL, NULL),
    ('MODALIDAD_CONTRATO', 'PRACTICANTE', 'Practicante', NULL, 20, FALSE, NULL, NULL),
    ('REGIMEN_PENSIONARIO', 'ONP', 'ONP', NULL, 10, TRUE, NULL, NULL),
    ('REGIMEN_PENSIONARIO', 'AFP', 'AFP', NULL, 20, FALSE, NULL, NULL),
    ('REGIMEN_PENSIONARIO', 'NINGUNO', 'Sin régimen', NULL, 30, FALSE, NULL, NULL),
    ('ESTADO_CONTRATO', 'VIGENTE', 'Vigente', 'ok', 10, TRUE, NULL, NULL),
    ('ESTADO_CONTRATO', 'FINALIZADO', 'Finalizado', 'muted', 20, FALSE, NULL, NULL),
    ('ESTADO_CONTRATO', 'ANULADO', 'Anulado', 'danger', 30, FALSE, NULL, NULL),
    ('ESTADO_SOLICITUD', 'PENDIENTE', 'Pendiente', 'warn', 10, TRUE, NULL, NULL),
    ('ESTADO_SOLICITUD', 'APROBADO', 'Aprobado', 'ok', 20, FALSE, NULL, NULL),
    ('ESTADO_SOLICITUD', 'RECHAZADO', 'Rechazado', 'danger', 30, FALSE, NULL, NULL),
    ('ESTADO_SOLICITUD', 'CANCELADO', 'Cancelado', 'danger', 40, FALSE, NULL, NULL),
    ('ESTADO_PASO', 'PENDIENTE', 'Pendiente', 'muted', 10, TRUE, NULL, NULL),
    ('ESTADO_PASO', 'EN_CURSO', 'En curso', 'warn', 20, FALSE, NULL, NULL),
    ('ESTADO_PASO', 'APROBADO', 'Aprobado', 'ok', 30, FALSE, NULL, NULL),
    ('ESTADO_PASO', 'RECHAZADO', 'Rechazado', 'danger', 40, FALSE, NULL, NULL),
    ('ESTADO_PASO', 'OMITIDO', 'Omitido', 'muted', 50, FALSE, NULL, NULL),
    ('ESTADO_PASO', 'CANCELADO', 'Cancelado', 'danger', 60, FALSE, NULL, NULL),
    ('TIPO_MARCACION', 'INGRESO', 'Ingreso', 'info', 10, TRUE, NULL, NULL),
    ('TIPO_MARCACION', 'SALIDA', 'Salida', 'neutral', 20, FALSE, NULL, NULL),
    ('ORIGEN_MARCACION', 'WEB', 'Web', NULL, 10, TRUE, NULL, NULL),
    ('ORIGEN_MARCACION', 'MOVIL', 'Móvil', NULL, 20, FALSE, NULL, NULL),
    ('ORIGEN_MARCACION', 'MANUAL', 'Manual', NULL, 30, FALSE, NULL, NULL),
    ('ORIGEN_MARCACION', 'CORRECCION', 'Corrección', NULL, 40, FALSE, NULL, NULL),
    ('ESTADO_PLANILLA', 'BORRADOR', 'Borrador', 'muted', 10, TRUE, NULL, NULL),
    ('ESTADO_PLANILLA', 'CALCULADA', 'Calculada', 'info', 20, FALSE, NULL, NULL),
    ('ESTADO_PLANILLA', 'CERRADA', 'Cerrada', 'ok', 30, FALSE, NULL, NULL),
    ('ESTADO_PLANILLA', 'ANULADA', 'Anulada', 'danger', 40, FALSE, NULL, NULL),
    ('ESTADO_ASIENTO', 'BORRADOR', 'Borrador', 'muted', 10, FALSE, NULL, NULL),
    ('ESTADO_ASIENTO', 'CONTABILIZADO', 'Contabilizado', 'ok', 20, TRUE, NULL, NULL),
    ('ESTADO_ASIENTO', 'ANULADO', 'Anulado', 'danger', 30, FALSE, NULL, NULL),
    ('ESTADO_EVALUACION', 'BORRADOR', 'Borrador', 'muted', 10, FALSE, NULL, NULL),
    ('ESTADO_EVALUACION', 'CERRADA', 'Cerrada', 'ok', 20, TRUE, NULL, NULL),
    ('ESTADO_CONVOCATORIA', 'ABIERTA', 'Abierta', 'ok', 10, TRUE, NULL, NULL),
    ('ESTADO_CONVOCATORIA', 'CERRADA', 'Cerrada', 'muted', 20, FALSE, NULL, NULL),
    ('ESTADO_CONVOCATORIA', 'CANCELADA', 'Cancelada', 'danger', 30, FALSE, NULL, NULL),
    ('ESTADO_POSTULACION', 'POSTULADO', 'Postulado', 'muted', 10, TRUE, NULL, NULL),
    ('ESTADO_POSTULACION', 'ENTREVISTA', 'Entrevista', 'warn', 20, FALSE, NULL, NULL),
    ('ESTADO_POSTULACION', 'SELECCIONADO', 'Seleccionado', 'info', 30, FALSE, NULL, NULL),
    ('ESTADO_POSTULACION', 'CONTRATADO', 'Contratado', 'ok', 40, FALSE, NULL, NULL),
    ('ESTADO_POSTULACION', 'DESCARTADO', 'Descartado', 'danger', 50, FALSE, NULL, NULL),
    ('TIPO_ORIGEN_FLUJO', 'PERMISO', 'Permiso', NULL, 10, TRUE, NULL, NULL),
    ('TIPO_ORIGEN_FLUJO', 'HORA_EXTRA', 'Horas extras', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_APROBADOR', 'JEFE_INMEDIATO', 'Jefe inmediato', NULL, 10, TRUE, NULL, NULL),
    ('TIPO_APROBADOR', 'ROL', 'Perfil', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_APROBADOR', 'USUARIO', 'Usuario específico', NULL, 30, FALSE, NULL, NULL),
    ('TIPO_APROBADOR', 'SOLICITANTE', 'Solicitante', 'info', 40, FALSE, NULL, NULL),
    ('TIPO_ACTIVIDAD', 'CARGA', 'Carga / evidencia', 'info', 10, FALSE, NULL, NULL),
    ('TIPO_ACTIVIDAD', 'DERIVACION', 'Derivación', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_ACTIVIDAD', 'DECISION', 'Decisión', 'warn', 30, TRUE, NULL, NULL),
    ('ACCION_NO_CONFORME', 'CERRAR', 'Rechazar solicitud', 'danger', 10, TRUE, NULL, NULL),
    ('ACCION_NO_CONFORME', 'DEVOLVER', 'Devolver a paso', 'warn', 20, FALSE, NULL, NULL),
    ('TIPO_REPORTE', 'PERMISOS', 'Permisos', NULL, 10, TRUE, NULL, NULL),
    ('TIPO_REPORTE', 'HORAS_EXTRAS', 'Horas extras', NULL, 20, FALSE, NULL, NULL),
    ('TIPO_REPORTE', 'ASISTENCIA', 'Asistencia', NULL, 30, FALSE, NULL, NULL),
    ('TIPO_REPORTE', 'TRABAJADORES', 'Personal', NULL, 40, FALSE, NULL, NULL),
    ('TIPO_REPORTE', 'USUARIOS', 'Usuarios', NULL, 50, FALSE, NULL, NULL),
    ('TIPO_NOTIFICACION', 'BANDEJA', 'Por aprobar', 'warn', 10, FALSE, NULL, NULL),
    ('TIPO_NOTIFICACION', 'APROBADA', 'Aprobada', 'ok', 20, FALSE, NULL, NULL),
    ('TIPO_NOTIFICACION', 'RECHAZADA', 'Rechazada', 'danger', 30, FALSE, NULL, NULL),
    ('USO_CUENTA', 'SUELDOS', 'Sueldos (debe)', NULL, 10, TRUE, NULL, NULL),
    ('USO_CUENTA', 'ESSALUD_GASTO', 'EsSalud gasto (debe)', NULL, 20, FALSE, NULL, NULL),
    ('USO_CUENTA', 'ONP_POR_PAGAR', 'ONP por pagar', NULL, 30, FALSE, NULL, NULL),
    ('USO_CUENTA', 'AFP_POR_PAGAR', 'AFP por pagar', NULL, 40, FALSE, NULL, NULL),
    ('USO_CUENTA', 'QUINTA_POR_PAGAR', 'Renta de 5ta por pagar', NULL, 50, FALSE, NULL, NULL),
    ('USO_CUENTA', 'ESSALUD_POR_PAGAR', 'EsSalud por pagar', NULL, 60, FALSE, NULL, NULL),
    ('USO_CUENTA', 'REMU_POR_PAGAR', 'Remuneraciones por pagar', NULL, 70, FALSE, NULL, NULL),
    ('USO_CUENTA', 'DESC_AUSENCIAS', 'Descuentos por ausencias', NULL, 80, FALSE, NULL, NULL),
    ('NATURALEZA_CUENTA', 'GASTO', 'Gasto', NULL, 10, TRUE, NULL, NULL),
    ('NATURALEZA_CUENTA', 'PASIVO', 'Pasivo', NULL, 20, FALSE, NULL, NULL),
    ('NATURALEZA_CUENTA', 'ACTIVO', 'Activo', NULL, 30, FALSE, NULL, NULL),
    ('GRUPO_MENU', 'Operación', 'Operación', NULL, 10, TRUE, NULL, NULL),
    ('GRUPO_MENU', 'Administración', 'Administración', NULL, 20, FALSE, NULL, NULL),
    ('GRUPO_MENU', 'Gestión', 'Gestión', NULL, 30, FALSE, NULL, NULL),
    ('GRUPO_MENU', 'Control', 'Control', NULL, 40, FALSE, NULL, NULL),
    ('CRITERIO_EVALUACION', 'PUNTUALIDAD', 'Puntualidad', NULL, 10, FALSE, NULL, NULL),
    ('CRITERIO_EVALUACION', 'CALIDAD', 'Calidad del trabajo', NULL, 20, FALSE, NULL, NULL),
    ('CRITERIO_EVALUACION', 'COOPERACION', 'Cooperación', NULL, 30, FALSE, NULL, NULL),
    ('CRITERIO_EVALUACION', 'INICIATIVA', 'Iniciativa', NULL, 40, FALSE, NULL, NULL),
    ('ESTADO_REGISTRO', 'ACTIVO', 'Activo', 'ok', 10, TRUE, NULL, NULL),
    ('ESTADO_REGISTRO', 'INACTIVO', 'Inactivo', 'danger', 20, FALSE, NULL, NULL),
    ('ESTADO_REGISTRO', 'SISTEMA', 'Sistema', 'neutral', 30, FALSE, NULL, NULL),
    ('SUSTENTO', 'OBLIGATORIO', 'Obligatorio', 'neutral', 10, FALSE, NULL, NULL),
    ('SUSTENTO', 'OPCIONAL', 'Opcional', 'warn', 20, TRUE, NULL, NULL);

INSERT INTO rol (codigo, nombre, descripcion, es_sistema) VALUES
    ('ADMIN', 'Administrador', 'Administra usuarios, roles, configuración y auditoría. No participa en los circuitos.', TRUE),
    ('GERENCIA', 'Gerencia', 'Autoriza vacaciones, comisiones y decisiones de alto impacto', FALSE),
    ('RRHH', 'Recursos Humanos', 'Valida solicitudes, gestiona personal y genera reportes', FALSE),
    ('JEFE', 'Jefe de área', 'Aprueba el primer paso de los trámites de su equipo (el asignado sale del organigrama)', FALSE),
    ('EMPLEADO', 'Colaborador', 'Registra asistencia, permisos y horas extras propias', FALSE);

UPDATE rol g SET id_rol_suplente = a.id_rol
FROM rol a
WHERE g.codigo = 'GERENCIA' AND a.codigo = 'ADMIN';

INSERT INTO permiso_funcional (codigo, nombre, modulo) VALUES
    ('PERSONAL_REGISTRAR', 'Registrar trabajador', 'PERSONAL'),
    ('PERSONAL_ACTUALIZAR', 'Actualizar trabajador', 'PERSONAL'),
    ('PERSONAL_CONSULTAR', 'Consultar trabajador', 'PERSONAL'),
    ('PERSONAL_CARGAR_EXCEL', 'Cargar trabajadores desde Excel', 'PERSONAL'),
    ('ORGANIGRAMA_CONSULTAR', 'Consultar organigrama', 'ORGANIGRAMA'),
    ('ORGANIGRAMA_GESTIONAR', 'Reasignar, promover y cesar en el organigrama', 'ORGANIGRAMA'),
    ('PERMISO_REGISTRAR', 'Registrar solicitud de permiso', 'PERMISOS'),
    ('PERMISO_CONSULTAR_PROPIO', 'Consultar estado de permiso propio', 'PERMISOS'),
    ('PERMISO_APROBAR', 'Aprobar o rechazar permiso', 'PERMISOS'),
    ('PERMISO_GESTIONAR', 'Gestionar solicitudes de permisos', 'PERMISOS'),
    ('HEXTRA_REGISTRAR', 'Registrar horas extras', 'HORAS_EXTRAS'),
    ('HEXTRA_CONSULTAR_PROPIO', 'Consultar solicitud de horas extras propia', 'HORAS_EXTRAS'),
    ('HEXTRA_APROBAR', 'Aprobar o rechazar horas extras', 'HORAS_EXTRAS'),
    ('HEXTRA_GESTIONAR', 'Supervisar horas extras', 'HORAS_EXTRAS'),
    ('ASISTENCIA_MARCAR', 'Registrar marcación de asistencia', 'ASISTENCIA'),
    ('ASISTENCIA_CONSULTAR_PROPIA', 'Consultar historial de asistencia propio', 'ASISTENCIA'),
    ('ASISTENCIA_GESTIONAR', 'Gestionar registros de asistencia', 'ASISTENCIA'),
    ('USUARIO_GESTIONAR', 'Gestionar usuarios y roles', 'USUARIOS'),
    ('REPORTE_PERMISOS', 'Generar reporte de permisos', 'REPORTES'),
    ('REPORTE_HORAS_EXTRAS', 'Generar reporte de horas extras', 'REPORTES'),
    ('REPORTE_ASISTENCIA', 'Generar reporte de asistencia', 'REPORTES'),
    ('REPORTE_USUARIOS', 'Generar reporte de usuarios', 'REPORTES'),
    ('AUDITORIA_CONSULTAR', 'Consultar auditoría y trazabilidad', 'AUDITORIA'),
    ('FLUJO_CONFIGURAR', 'Configurar flujos de aprobación', 'APROBACIONES'),
    ('CONTRATO_GESTIONAR', 'Gestionar contratos', 'CONTRATOS'),
    ('PLANILLA_GESTIONAR', 'Calcular, cerrar y exportar planillas', 'PLANILLAS'),
    ('CONTABILIDAD_CONSULTAR', 'Consultar asientos contables', 'CONTABILIDAD'),
    ('MAESTRO_GESTIONAR', 'Gestionar maestros, catálogos y parámetros', 'MAESTROS'),
    ('RECLUTAMIENTO_GESTIONAR', 'Gestionar convocatorias y postulantes', 'RECLUTAMIENTO'),
    ('USUARIO_CONSULTAR', 'Consultar cuentas de usuario', 'USUARIOS'),
    ('ROL_GESTIONAR', 'Gestionar perfiles y permisos', 'SEGURIDAD'),
    ('MENU_GESTIONAR', 'Gestionar opciones de menú', 'SEGURIDAD'),
    ('DESEMPENO_REGISTRAR', 'Registrar evaluaciones de desempeño', 'DESEMPENO'),
    ('ALCANCE_TOTAL', 'Ver y gestionar información de todo el personal', 'ALCANCE'),
    ('ALCANCE_ORGANIZACION', 'Consultar información de todo el personal', 'ALCANCE'),
    ('ALCANCE_EQUIPO', 'Gestionar a su equipo directo', 'ALCANCE');

-- ADMIN tiene todo salvo los alcances parciales (ya tiene ALCANCE_TOTAL).
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
CROSS JOIN permiso_funcional p
WHERE r.codigo = 'ADMIN'
  AND p.codigo NOT IN ('ALCANCE_ORGANIZACION', 'ALCANCE_EQUIPO');

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso_funcional p ON p.codigo IN (
    'PERSONAL_REGISTRAR', 'PERSONAL_ACTUALIZAR', 'PERSONAL_CONSULTAR', 'PERSONAL_CARGAR_EXCEL',
    'ORGANIGRAMA_CONSULTAR', 'ORGANIGRAMA_GESTIONAR',
    'PERMISO_REGISTRAR', 'PERMISO_CONSULTAR_PROPIO', 'PERMISO_APROBAR', 'PERMISO_GESTIONAR',
    'HEXTRA_REGISTRAR', 'HEXTRA_CONSULTAR_PROPIO', 'HEXTRA_APROBAR', 'HEXTRA_GESTIONAR',
    'ASISTENCIA_MARCAR', 'ASISTENCIA_CONSULTAR_PROPIA', 'ASISTENCIA_GESTIONAR',
    'REPORTE_PERMISOS', 'REPORTE_HORAS_EXTRAS', 'REPORTE_ASISTENCIA', 'REPORTE_USUARIOS',
    'AUDITORIA_CONSULTAR', 'FLUJO_CONFIGURAR',
    'CONTRATO_GESTIONAR', 'PLANILLA_GESTIONAR', 'CONTABILIDAD_CONSULTAR', 'MAESTRO_GESTIONAR',
    'RECLUTAMIENTO_GESTIONAR', 'USUARIO_CONSULTAR', 'DESEMPENO_REGISTRAR', 'ALCANCE_TOTAL'
)
WHERE r.codigo = 'RRHH';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso_funcional p ON p.codigo IN (
    'PERMISO_REGISTRAR', 'PERMISO_APROBAR', 'PERMISO_CONSULTAR_PROPIO',
    'HEXTRA_REGISTRAR', 'HEXTRA_APROBAR', 'HEXTRA_CONSULTAR_PROPIO',
    'ASISTENCIA_MARCAR', 'ASISTENCIA_CONSULTAR_PROPIA',
    'DESEMPENO_REGISTRAR', 'ALCANCE_EQUIPO'
)
WHERE r.codigo = 'JEFE';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso_funcional p ON p.codigo IN (
    'PERMISO_REGISTRAR', 'PERMISO_APROBAR', 'PERMISO_CONSULTAR_PROPIO',
    'HEXTRA_REGISTRAR', 'HEXTRA_APROBAR', 'HEXTRA_CONSULTAR_PROPIO',
    'ASISTENCIA_MARCAR', 'ASISTENCIA_CONSULTAR_PROPIA',
    'PERSONAL_CONSULTAR', 'ORGANIGRAMA_CONSULTAR',
    'REPORTE_PERMISOS', 'REPORTE_HORAS_EXTRAS', 'REPORTE_ASISTENCIA',
    'DESEMPENO_REGISTRAR', 'ALCANCE_ORGANIZACION'
)
WHERE r.codigo = 'GERENCIA';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r
JOIN permiso_funcional p ON p.codigo IN (
    'PERMISO_REGISTRAR', 'PERMISO_CONSULTAR_PROPIO',
    'HEXTRA_REGISTRAR', 'HEXTRA_CONSULTAR_PROPIO',
    'ASISTENCIA_MARCAR', 'ASISTENCIA_CONSULTAR_PROPIA'
)
WHERE r.codigo = 'EMPLEADO';

INSERT INTO menu_item (codigo, etiqueta, ruta, icono, grupo, descripcion, orden) VALUES
    ('INICIO', 'Inicio', '/', 'Home', 'Operación', 'Resumen de la sesión y accesos del perfil.', 10),
    ('BANDEJA', 'Bandeja', '/bandeja', 'Inbox', 'Operación', 'Atender y seguir solicitudes del circuito.', 20),
    ('PERMISOS', 'Permisos', '/permisos', 'ClipboardCheck', 'Operación', 'Registrar y seguir solicitudes de permiso.', 30),
    ('HORAS_EXTRAS', 'Horas extras', '/horas-extras', 'Clock3', 'Operación', 'Registrar y consultar tiempo extra.', 40),
    ('MARCAR', 'Marcar', '/marcar', 'LogIn', 'Operación', 'Registrar entrada o salida del día.', 50),
    ('ASISTENCIA', 'Asistencia', '/asistencia', 'Fingerprint', 'Operación', 'Consultar el historial de marcaciones.', 60),
    ('PERFIL', 'Mi perfil', '/perfil', 'User', 'Operación', 'Ficha de personal y datos de la cuenta.', 70),
    ('PERSONAL', 'Personal', '/empleados', 'Users', 'Administración', 'Directorio, alta y carga de colaboradores.', 80),
    ('ORGANIGRAMA', 'Organigrama', '/organigrama', 'Network', 'Administración', 'Jerarquía: gerencia, jefes de área y colaboradores.', 82),
    ('CONTRATOS', 'Contratos', '/contratos', 'FileText', 'Administración', 'Modalidad, horario y vigencia del vínculo laboral.', 85),
    ('MAESTROS', 'Maestros', '/maestros', 'Library', 'Administración', 'Áreas, cargos, horarios, tipos de permiso, parámetros y plan de cuentas.', 88),
    ('USUARIOS', 'Usuarios', '/usuarios', 'UserCog', 'Administración', 'Cuentas de acceso y asignación de perfil.', 90),
    ('ROLES', 'Roles', '/roles', 'KeyRound', 'Administración', 'Mantenedor de perfiles, menús y permisos.', 92),
    ('MENU', 'Menú', '/menu', 'List', 'Administración', 'Mantenedor de opciones de menú por perfil.', 95),
    ('FLUJOS', 'Flujos', '/flujos', 'GitBranch', 'Administración', 'Circuitos de aprobación.', 100),
    ('PLANILLAS', 'Planillas', '/planillas', 'Wallet', 'Gestión', 'Cálculo mensual de remuneraciones y boletas.', 102),
    ('CONTABILIDAD', 'Contabilidad', '/contabilidad', 'BookOpen', 'Gestión', 'Asientos generados al cerrar la planilla.', 104),
    ('DESEMPENO', 'Desempeño', '/desempeno', 'Star', 'Gestión', 'Evaluación periódica del colaborador.', 106),
    ('RECLUTAMIENTO', 'Reclutamiento', '/reclutamiento', 'UserPlus', 'Gestión', 'Convocatorias y seguimiento de postulantes.', 108),
    ('REPORTES', 'Reportes', '/reportes', 'FileSpreadsheet', 'Control', 'Exportar permisos, asistencia y personal.', 110),
    ('AUDITORIA', 'Auditoría', '/auditoria', 'Shield', 'Control', 'Trazabilidad de operaciones.', 120);

UPDATE menu_item SET es_sistema = TRUE WHERE codigo IN ('MENU', 'ROLES');

INSERT INTO menu_rol (id_menu, id_rol)
SELECT m.id_menu, r.id_rol
FROM menu_item m
CROSS JOIN rol r
WHERE r.codigo = 'ADMIN';

INSERT INTO menu_rol (id_menu, id_rol)
SELECT m.id_menu, r.id_rol
FROM menu_item m
JOIN rol r ON r.codigo = 'RRHH'
WHERE m.codigo IN (
    'INICIO', 'BANDEJA', 'PERMISOS', 'HORAS_EXTRAS', 'MARCAR', 'ASISTENCIA', 'PERFIL',
    'PERSONAL', 'ORGANIGRAMA', 'CONTRATOS', 'MAESTROS', 'USUARIOS', 'FLUJOS',
    'PLANILLAS', 'CONTABILIDAD', 'DESEMPENO', 'RECLUTAMIENTO',
    'REPORTES', 'AUDITORIA'
);

INSERT INTO menu_rol (id_menu, id_rol)
SELECT m.id_menu, r.id_rol
FROM menu_item m
JOIN rol r ON r.codigo = 'JEFE'
WHERE m.codigo IN ('INICIO', 'BANDEJA', 'PERMISOS', 'HORAS_EXTRAS', 'MARCAR', 'ASISTENCIA', 'PERFIL', 'DESEMPENO');

INSERT INTO menu_rol (id_menu, id_rol)
SELECT m.id_menu, r.id_rol
FROM menu_item m
JOIN rol r ON r.codigo = 'GERENCIA'
WHERE m.codigo IN (
    'INICIO', 'BANDEJA', 'PERMISOS', 'HORAS_EXTRAS', 'MARCAR', 'ASISTENCIA', 'PERFIL',
    'PERSONAL', 'ORGANIGRAMA', 'DESEMPENO', 'REPORTES'
);

INSERT INTO menu_rol (id_menu, id_rol)
SELECT m.id_menu, r.id_rol
FROM menu_item m
JOIN rol r ON r.codigo = 'EMPLEADO'
WHERE m.codigo IN ('INICIO', 'BANDEJA', 'PERMISOS', 'HORAS_EXTRAS', 'MARCAR', 'ASISTENCIA', 'PERFIL');

-- Organigrama demo:
-- Mechan (Gerente General)
--   └─ Vargas (Subgerente General)
--         ├─ Pantoja (Jefe Contabilidad) → Pinedo (colaboradora)
--         └─ Reyes (Jefe RR. HH.)
INSERT INTO empleado (
    codigo_empleado, tipo_documento, numero_documento,
    nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo,
    correo_institucional, telefono, direccion, fecha_ingreso,
    id_area, id_cargo, id_horario, tipo_contrato, estado, id_jefe_inmediato
) VALUES
    ('AND-001', 'DNI', '70123456', 'Jesús', 'Mechan', 'Gonzales', '1994-03-12', 'M',
     'jesus.mechan@andina.pe', '999111001', 'Av. Javier Prado 1200, San Isidro', '2021-11-08',
     (SELECT id_area FROM area WHERE nombre = 'Gerencia'),
     (SELECT id_cargo FROM cargo WHERE nombre = 'Gerente General'),
     (SELECT id_horario FROM horario_laboral WHERE nombre = 'Jornada gerencial'),
     'PLANILLA', 'ACTIVO', NULL);

INSERT INTO empleado (
    codigo_empleado, tipo_documento, numero_documento,
    nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo,
    correo_institucional, telefono, direccion, fecha_ingreso,
    id_area, id_cargo, id_horario, tipo_contrato, estado, id_jefe_inmediato
) VALUES
    ('AND-005', 'DNI', '70567890', 'María', 'Vargas', 'Salas', '1988-01-15', 'F',
     'maria.vargas@andina.pe', '999111005', 'Av. El Polo 210, Surco', '2018-02-01',
     (SELECT id_area FROM area WHERE nombre = 'Gerencia'),
     (SELECT id_cargo FROM cargo WHERE nombre = 'Subgerente General'),
     (SELECT id_horario FROM horario_laboral WHERE nombre = 'Jornada gerencial'),
     'PLANILLA', 'ACTIVO',
     (SELECT id_empleado FROM empleado WHERE codigo_empleado = 'AND-001'));

INSERT INTO empleado (
    codigo_empleado, tipo_documento, numero_documento,
    nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo,
    correo_institucional, telefono, direccion, fecha_ingreso,
    id_area, id_cargo, id_horario, tipo_contrato, estado, id_jefe_inmediato
) VALUES
    ('AND-002', 'DNI', '70234567', 'Jesús', 'Pantoja', 'Pantoja', '1990-07-21', 'M',
     'jesus.pantoja@andina.pe', '999111002', 'Av. Arequipa 890, Lince', '2019-07-10',
     (SELECT id_area FROM area WHERE nombre = 'Contabilidad'),
     (SELECT id_cargo FROM cargo WHERE nombre = 'Jefe de Contabilidad'),
     (SELECT id_horario FROM horario_laboral WHERE nombre = 'Jornada administrativa'),
     'PLANILLA', 'ACTIVO',
     (SELECT id_empleado FROM empleado WHERE codigo_empleado = 'AND-005'));

INSERT INTO empleado (
    codigo_empleado, tipo_documento, numero_documento,
    nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo,
    correo_institucional, telefono, direccion, fecha_ingreso,
    id_area, id_cargo, id_horario, tipo_contrato, estado, id_jefe_inmediato
) VALUES
    ('AND-003', 'DNI', '70678901', 'Isabel', 'Pinedo', 'Rojas', '1997-08-22', 'F',
     'isabel.pinedo@andina.pe', '999111003', 'Av. Universitaria 880, Los Olivos', '2025-06-02',
     (SELECT id_area FROM area WHERE nombre = 'Contabilidad'),
     (SELECT id_cargo FROM cargo WHERE nombre = 'Asistente Contable'),
     (SELECT id_horario FROM horario_laboral WHERE nombre = 'Jornada administrativa'),
     'PLANILLA', 'ACTIVO',
     (SELECT id_empleado FROM empleado WHERE codigo_empleado = 'AND-002'));

INSERT INTO empleado (
    codigo_empleado, tipo_documento, numero_documento,
    nombres, apellido_paterno, apellido_materno, fecha_nacimiento, sexo,
    correo_institucional, telefono, direccion, fecha_ingreso,
    id_area, id_cargo, id_horario, tipo_contrato, estado, id_jefe_inmediato
) VALUES
    ('AND-004', 'DNI', '70456789', 'Carla', 'Reyes', 'Huamán', '1992-09-18', 'F',
     'carla.reyes@andina.pe', '999111004', 'Jr. De la Unión 450, Lima', '2020-03-02',
     (SELECT id_area FROM area WHERE nombre = 'Recursos Humanos'),
     (SELECT id_cargo FROM cargo WHERE nombre = 'Jefe de Recursos Humanos'),
     (SELECT id_horario FROM horario_laboral WHERE nombre = 'Jornada administrativa'),
     'PLANILLA', 'ACTIVO',
     (SELECT id_empleado FROM empleado WHERE codigo_empleado = 'AND-005'));

INSERT INTO usuario (id_empleado, id_rol, nombre_usuario, correo, password_hash, activo)
SELECT e.id_empleado, r.id_rol, v.nombre_usuario, e.correo_institucional,
       crypt('Andina2026', gen_salt('bf')), TRUE
FROM (VALUES
    ('AND-001', 'jesus.mechan',  'ADMIN'),
    ('AND-002', 'jesus.pantoja', 'JEFE'),
    ('AND-003', 'isabel.pinedo', 'EMPLEADO'),
    ('AND-004', 'carla.reyes',   'RRHH'),
    ('AND-005', 'maria.vargas',  'GERENCIA')
) AS v(codigo_empleado, nombre_usuario, codigo_rol)
JOIN empleado e ON e.codigo_empleado = v.codigo_empleado
JOIN rol r ON r.codigo = v.codigo_rol;

INSERT INTO contrato (
    codigo, id_empleado, modalidad, id_horario, fecha_inicio, estado, observaciones,
    remuneracion_basica, regimen_pensionario, afp_nombre, regimen_laboral, tiene_asignacion_familiar
)
SELECT v.codigo, e.id_empleado, v.modalidad::modalidad_contrato, e.id_horario, e.fecha_ingreso, 'VIGENTE',
       'Contrato inicial de demostración', v.remuneracion,
       v.regimen::regimen_pensionario, v.afp, 'GENERAL', v.asignacion
FROM (VALUES
    ('CTR-001', 'AND-001', 'COLABORADOR', 4200::NUMERIC, 'ONP', NULL, TRUE),
    ('CTR-002', 'AND-002', 'COLABORADOR', 3800::NUMERIC, 'AFP', 'INTEGRA', TRUE),
    ('CTR-003', 'AND-003', 'COLABORADOR', 3200::NUMERIC, 'AFP', 'HABITAT', FALSE),
    ('CTR-004', 'AND-004', 'COLABORADOR', 3600::NUMERIC, 'ONP', NULL, FALSE),
    ('CTR-005', 'AND-005', 'COLABORADOR', 4000::NUMERIC, 'AFP', 'PRIMA', TRUE)
) AS v(codigo, codigo_empleado, modalidad, remuneracion, regimen, afp, asignacion)
JOIN empleado e ON e.codigo_empleado = v.codigo_empleado;

INSERT INTO cuenta_contable (codigo, nombre, uso, naturaleza) VALUES
    ('6211', 'Sueldos y salarios', 'SUELDOS', 'GASTO'),
    ('6271', 'EsSalud', 'ESSALUD_GASTO', 'GASTO'),
    ('4031', 'ONP por pagar', 'ONP_POR_PAGAR', 'PASIVO'),
    ('4032', 'EsSalud por pagar', 'ESSALUD_POR_PAGAR', 'PASIVO'),
    ('4033', 'AFP por pagar', 'AFP_POR_PAGAR', 'PASIVO'),
    ('4017', 'Renta 5ta categoría por pagar', 'QUINTA_POR_PAGAR', 'PASIVO'),
    ('4111', 'Remuneraciones por pagar', 'REMU_POR_PAGAR', 'PASIVO'),
    ('4699', 'Descuentos por ausencias', 'DESC_AUSENCIAS', 'PASIVO');

INSERT INTO convocatoria (codigo, puesto, id_area, vacantes, fecha_inicio, fecha_fin, descripcion, estado)
SELECT 'CONV-001', 'Analista contable junior', a.id_area, 1, CURRENT_DATE - 10, CURRENT_DATE + 20,
       'Convocatoria de demostración para el área contable.', 'ABIERTA'
FROM area a
WHERE a.nombre ILIKE '%contab%'
LIMIT 1;

INSERT INTO configuracion_aprobacion (codigo, nombre, tipo_origen, id_tipo_permiso, descripcion) VALUES
    ('CFG-PERMISO-DEFAULT', 'Permiso genérico', 'PERMISO', NULL,
     'Flujo por defecto si un tipo de permiso no tiene circuito propio.'),
    ('CFG-PERMISO-PARTICULAR', 'Permiso particular', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'PARTICULAR'),
     'Solo jefe inmediato.'),
    ('CFG-PERMISO-SALUD', 'Descanso médico', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'SALUD'),
     'Solicitante adjunta certificado/CITT; RR. HH. valida plazo 72h y cierra. El jefe solo es notificado.'),
    ('CFG-PERMISO-VACACIONES', 'Vacaciones', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'VACACIONES'),
     'Jefe inmediato, RR. HH. y Gerencia.'),
    ('CFG-PERMISO-CAPACITACION', 'Capacitación', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'CAPACITACION'),
     'Jefe inmediato y RR. HH.'),
    ('CFG-PERMISO-COMISION', 'Comisión de servicios', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'COMISION'),
     'Jefe inmediato y Gerencia.'),
    ('CFG-PERMISO-DUELO', 'Permiso por duelo', 'PERMISO',
     (SELECT id_tipo_permiso FROM tipo_permiso WHERE codigo = 'DUELO'),
     'Solicitante carga sustento; el jefe puede devolver; RR. HH. cierra.'),
    ('CFG-HEXTRA', 'Horas extras', 'HORA_EXTRA', NULL,
     'Jefe inmediato y validación de RR. HH.');

INSERT INTO configuracion_aprobacion_detalle (
    id_configuracion, numero_paso, nombre_paso, tipo_aprobador, id_rol, id_usuario,
    es_obligatorio, requiere_adjunto, tipo_actividad, accion_no_conforme, numero_paso_devolver
)
SELECT c.id_configuracion, v.numero_paso, v.nombre_paso, v.tipo_aprobador::tipo_aprobador,
       r.id_rol, u.id_usuario, v.es_obligatorio, v.requiere_adjunto,
       v.tipo_actividad::tipo_actividad, v.accion_no_conforme::accion_no_conforme, v.numero_paso_devolver
FROM (VALUES
    ('CFG-PERMISO-DEFAULT', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-PARTICULAR', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-SALUD', 1, 'Adjuntar certificado médico / CITT', 'SOLICITANTE', NULL, NULL, TRUE, TRUE, 'CARGA', NULL, NULL),
    ('CFG-PERMISO-SALUD', 2, 'Verificar validez y plazo (72h)', 'ROL', 'RRHH', NULL, TRUE, FALSE, 'DECISION', 'DEVOLVER', 1),
    ('CFG-PERMISO-VACACIONES', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-VACACIONES', 2, 'Validación de RR. HH.', 'ROL', 'RRHH', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-VACACIONES', 3, 'Autorización de Gerencia', 'ROL', 'GERENCIA', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-CAPACITACION', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-CAPACITACION', 2, 'Validación de RR. HH.', 'ROL', 'RRHH', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-COMISION', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-COMISION', 2, 'Autorización de Gerencia', 'ROL', 'GERENCIA', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-PERMISO-DUELO', 1, 'Adjuntar sustento', 'SOLICITANTE', NULL, NULL, TRUE, TRUE, 'CARGA', NULL, NULL),
    ('CFG-PERMISO-DUELO', 2, 'Revisar sustento', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'DEVOLVER', 1),
    ('CFG-PERMISO-DUELO', 3, 'Validación de RR. HH.', 'ROL', 'RRHH', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-HEXTRA', 1, 'Jefe inmediato', 'JEFE_INMEDIATO', NULL, NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL),
    ('CFG-HEXTRA', 2, 'Validación de RR. HH.', 'ROL', 'RRHH', NULL, TRUE, FALSE, 'DECISION', 'CERRAR', NULL)
) AS v(codigo, numero_paso, nombre_paso, tipo_aprobador, codigo_rol, nombre_usuario, es_obligatorio, requiere_adjunto,
       tipo_actividad, accion_no_conforme, numero_paso_devolver)
JOIN configuracion_aprobacion c ON c.codigo = v.codigo
LEFT JOIN rol r ON r.codigo = v.codigo_rol
LEFT JOIN usuario u ON u.nombre_usuario = v.nombre_usuario;

-- Asistencia de demostración: un INGRESO y una SALIDA por día hábil
-- desde el 3 de agosto de 2026 hasta hoy (America/Lima). Sin sábados ni domingo.
INSERT INTO marcacion (id_empleado, tipo, fecha_hora, origen, observacion, id_usuario_registro)
SELECT
    e.id_empleado,
    v.tipo::tipo_marcacion,
    ((d.dia + v.hora) + make_interval(mins => v.ajuste)) AT TIME ZONE 'America/Lima',
    'WEB',
    'Jornada ordinaria',
    u.id_usuario
FROM usuario u
JOIN empleado e ON e.id_empleado = u.id_empleado
JOIN horario_laboral h ON h.id_horario = e.id_horario
JOIN generate_series(
        DATE '2026-08-03',
        (CURRENT_TIMESTAMP AT TIME ZONE 'America/Lima')::date,
        INTERVAL '1 day'
     ) AS gs(ts) ON TRUE
CROSS JOIN LATERAL (SELECT gs.ts::date AS dia) AS d
CROSS JOIN LATERAL (
    VALUES
        ('INGRESO', h.hora_ingreso, (abs(hashtext(e.id_empleado::text || d.dia::text || 'I')) % 11) - 4),
        ('SALIDA',  h.hora_salida,  (abs(hashtext(e.id_empleado::text || d.dia::text || 'S')) % 16) - 2)
) AS v(tipo, hora, ajuste)
WHERE u.activo
  AND e.estado = 'ACTIVO'
  AND d.dia >= e.fecha_ingreso
  AND EXTRACT(ISODOW FROM d.dia) BETWEEN 1 AND 5
  AND NOT EXISTS (
        SELECT 1
        FROM marcacion m
        WHERE m.id_empleado = e.id_empleado
          AND m.tipo = v.tipo::tipo_marcacion
          AND m.fecha = d.dia
  );

-- El backend aplica db/06_configuracion_dinamica.sql al arrancar; esta marca evita
-- que repita sus ajustes de una sola vez sobre una base recién instalada.
INSERT INTO script_aplicado (codigo) VALUES ('06_configuracion_dinamica');

INSERT INTO auditoria (id_usuario, accion, entidad, id_entidad, detalle)
SELECT id_usuario, 'INICIALIZAR_BD', 'SISTEMA', NULL,
       jsonb_build_object(
           'origen', '02_data.sql',
           'empresa', 'Consultora Contable Andina S.A.C.',
           'colaboradores', 3
       )
FROM usuario
WHERE nombre_usuario = 'jesus.mechan';
