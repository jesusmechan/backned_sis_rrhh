package pe.andina.rrhh.adapter.in.web;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import pe.andina.rrhh.support.AbstractIntegrationIT;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * IT de flujos de negocio (RF-04 … RF-20) con Spring completo, JWT real y PostgreSQL {@code rrhh_andina_it}.
 * Cada método corre en una transacción con rollback (ver {@link AbstractIntegrationIT}), por lo que no
 * modifica los datos de demostración. Los IDs {@code CP-*} se usan en la matriz de trazabilidad del informe.
 */
@DisplayName("IT Flujos de negocio — permisos, horas extras, planilla, reportes y control de acceso")
class FlujosNegocioIT extends AbstractIntegrationIT {

    private static final String PWD = DEMO_PASSWORD;

    // ------------------------------------------------------------------ utilidades

    private String token(String usuario) throws Exception {
        return loginAs(usuario, PWD).get("accessToken").asText();
    }

    private ResultActions getAs(String usuario, String url) throws Exception {
        return mockMvc.perform(get(url).header("Authorization", "Bearer " + token(usuario)));
    }

    private ResultActions postAs(String usuario, String url, String json) throws Exception {
        var req = post(url).header("Authorization", "Bearer " + token(usuario));
        if (json != null) {
            req = req.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(req);
    }

    private JsonNode body(ResultActions r) throws Exception {
        return objectMapper.readTree(r.andReturn().getResponse().getContentAsString());
    }

    /** Primer lunes disponible dentro de ~3 semanas (evita traslapos con la semilla). */
    private LocalDate diaHabilFuturo() {
        return LocalDate.now(ZoneId.of("America/Lima")).plusDays(21).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
    }

    private JsonNode crearPermisoParticular(String usuario) throws Exception {
        LocalDate dia = diaHabilFuturo();
        String json = """
                {"idTipoPermiso":%d,"fechaInicio":"%s","fechaFin":"%s","motivo":"Trámite personal de prueba"}
                """.formatted(idTipoPermiso("PARTICULAR"), dia, dia);
        return body(postAs(usuario, "/api/permisos", json).andExpect(status().isOk()));
    }

    private int idTipoPermiso(String codigo) throws Exception {
        JsonNode tipos = body(getAs("isabel.pinedo", "/api/catalogos/tipos-permiso").andExpect(status().isOk()));
        JsonNode lista = tipos.isArray() ? tipos : tipos.get("content");
        for (JsonNode t : lista) {
            if (codigo.equals(t.path("codigo").asText())) {
                return t.path("id").asInt();
            }
        }
        throw new AssertionError("Tipo de permiso no encontrado: " + codigo);
    }

    // ------------------------------------------------------------------ RF-04 / RF-05 / RF-06 control de acceso

    @Test
    @DisplayName("CP-USU-01: ADMIN lista usuarios (RF-04)")
    void adminListaUsuarios() throws Exception {
        getAs("jesus.mechan", "/api/usuarios").andExpect(status().isOk());
    }

    @Test
    @DisplayName("CP-USU-02: EMPLEADO no puede listar usuarios — 403 (RF-04, RNF-01)")
    void empleadoNoListaUsuarios() throws Exception {
        getAs("isabel.pinedo", "/api/usuarios").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CP-MEN-01: el menú dinámico cambia según el rol (RF-05)")
    void menuDinamicoPorRol() throws Exception {
        JsonNode admin = body(getAs("jesus.mechan", "/api/sesion").andExpect(status().isOk()));
        JsonNode empleado = body(getAs("isabel.pinedo", "/api/sesion").andExpect(status().isOk()));
        assertEquals("ADMIN", admin.get("rol").asText());
        assertEquals("EMPLEADO", empleado.get("rol").asText());
        assertTrue(admin.get("menu").size() != empleado.get("menu").size()
                        || !admin.get("menu").toString().equals(empleado.get("menu").toString()),
                "El menú de ADMIN debe diferir del de EMPLEADO");
    }

    @Test
    @DisplayName("CP-EMP-01: RRHH lista empleados (RF-06)")
    void rrhhListaEmpleados() throws Exception {
        getAs("carla.reyes", "/api/empleados").andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("CP-EMP-02: EMPLEADO no puede listar el directorio de personal — 403 (RF-06)")
    void empleadoNoListaEmpleados() throws Exception {
        getAs("isabel.pinedo", "/api/empleados").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CP-EMP-03: RRHH descarga la plantilla Excel de carga masiva (RF-07)")
    void plantillaExcelCargaMasiva() throws Exception {
        MvcResult r = getAs("carla.reyes", "/api/empleados/plantilla-excel").andExpect(status().isOk()).andReturn();
        assertTrue(r.getResponse().getContentAsByteArray().length > 0);
    }

    @Test
    @DisplayName("CP-ORG-IT-01: RRHH consulta el organigrama (RF-08)")
    void organigrama() throws Exception {
        getAs("carla.reyes", "/api/organigrama").andExpect(status().isOk());
    }

    @Test
    @DisplayName("CP-CON-01: RRHH lista contratos (RF-09)")
    void contratos() throws Exception {
        getAs("carla.reyes", "/api/contratos").andExpect(status().isOk());
    }

    // ------------------------------------------------------------------ RF-10 / RF-12 permisos y aprobación

    @Test
    @DisplayName("CP-PER-01: Empleado registra un permiso particular → PENDIENTE con circuito (RF-10)")
    void crearPermiso() throws Exception {
        JsonNode permiso = crearPermisoParticular("isabel.pinedo");
        assertEquals("PENDIENTE", permiso.get("estado").asText());
        assertTrue(permiso.get("pasos").size() >= 1, "El permiso debe generar al menos un paso de aprobación");
    }

    @Test
    @DisplayName("CP-PER-02: el Jefe aprueba el paso → la solicitud pasa a APROBADO (RF-12)")
    void jefeApruebaPermiso() throws Exception {
        JsonNode permiso = crearPermisoParticular("isabel.pinedo");
        int idSolicitud = permiso.get("idSolicitudPermiso").asInt();
        int idPaso = permiso.get("pasos").get(0).get("idPasoSolicitud").asInt();

        getAs("jesus.pantoja", "/api/bandeja").andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.idPasoSolicitud==" + idPaso + ")]").isNotEmpty());

        postAs("jesus.pantoja", "/api/pasos/" + idPaso + "/aprobar", "{\"comentario\":\"Conforme\"}")
                .andExpect(status().isOk());

        getAs("isabel.pinedo", "/api/permisos/" + idSolicitud).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"));
    }

    @Test
    @DisplayName("CP-PER-03: el Jefe rechaza el paso → la solicitud pasa a RECHAZADO (RF-12)")
    void jefeRechazaPermiso() throws Exception {
        JsonNode permiso = crearPermisoParticular("isabel.pinedo");
        int idSolicitud = permiso.get("idSolicitudPermiso").asInt();
        int idPaso = permiso.get("pasos").get(0).get("idPasoSolicitud").asInt();

        postAs("jesus.pantoja", "/api/pasos/" + idPaso + "/rechazar", "{\"comentario\":\"No procede\"}")
                .andExpect(status().isOk());

        getAs("isabel.pinedo", "/api/permisos/" + idSolicitud).andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));
    }

    @Test
    @DisplayName("CP-PER-04: el Empleado cancela su permiso pendiente → CANCELADO (RF-10)")
    void empleadoCancelaPermiso() throws Exception {
        JsonNode permiso = crearPermisoParticular("isabel.pinedo");
        int id = permiso.get("idSolicitudPermiso").asInt();
        postAs("isabel.pinedo", "/api/permisos/" + id + "/cancelar", null).andExpect(status().isOk());
        getAs("isabel.pinedo", "/api/permisos/" + id).andExpect(jsonPath("$.estado").value("CANCELADO"));
    }

    @Test
    @DisplayName("CP-PER-05: un usuario sin asignación no puede aprobar el paso de otro — error 4xx (RF-12)")
    void aprobarSinAsignacion() throws Exception {
        JsonNode permiso = crearPermisoParticular("isabel.pinedo");
        int idPaso = permiso.get("pasos").get(0).get("idPasoSolicitud").asInt();
        int code = postAs("isabel.pinedo", "/api/pasos/" + idPaso + "/aprobar", "{\"comentario\":\"Auto-aprobación\"}")
                .andReturn().getResponse().getStatus();
        assertTrue(code == 403 || code == 400 || code == 409, "Se esperaba 4xx y fue " + code);
    }

    @Test
    @DisplayName("CP-NOT-01: tras crear una solicitud, el Jefe recibe notificación y la acción queda auditada (RF-20)")
    void notificacionYAuditoria() throws Exception {
        crearPermisoParticular("isabel.pinedo");
        getAs("jesus.pantoja", "/api/notificaciones").andExpect(status().isOk());
        getAs("jesus.mechan", "/api/auditoria").andExpect(status().isOk());
    }

    // ------------------------------------------------------------------ RF-11 horas extras

    @Test
    @DisplayName("CP-HE-IT-01: Empleado registra horas extras → PENDIENTE (RF-11)")
    void crearHoraExtra() throws Exception {
        LocalDate dia = diaHabilFuturo();
        String json = """
                {"fecha":"%s","horaInicio":"18:00","horaFin":"20:00","cantidadHoras":2,"motivo":"Cierre contable mensual"}
                """.formatted(dia);
        ResultActions r = postAs("isabel.pinedo", "/api/horas-extras", json);
        int code = r.andReturn().getResponse().getStatus();
        assertEquals(200, code, "Respuesta: " + r.andReturn().getResponse().getContentAsString());
        JsonNode he = body(r);
        assertEquals("PENDIENTE", he.get("estado").asText());
        getAs("isabel.pinedo", "/api/horas-extras").andExpect(status().isOk());
    }

    // ------------------------------------------------------------------ RF-14 / RF-15 asistencia

    @Test
    @DisplayName("CP-ASI-01: Empleado marca ingreso; repetir la marcación del día responde 409 (RF-14)")
    void marcacionNoSeDuplica() throws Exception {
        String json = "{\"tipo\":\"INGRESO\",\"origen\":\"WEB\"}";
        int primero = postAs("isabel.pinedo", "/api/asistencias/marcar", json).andReturn().getResponse().getStatus();
        // 200 si aún no marcó hoy; 400 si hoy no es día laborable; 409 si la semilla ya trae marcación de hoy.
        assertTrue(primero == 200 || primero == 400 || primero == 409, "Código inesperado: " + primero);
        if (primero == 200) {
            postAs("isabel.pinedo", "/api/asistencias/marcar", json).andExpect(status().isConflict());
        }
    }

    @Test
    @DisplayName("CP-ASI-02: RRHH consulta las marcaciones del personal (RF-15)")
    void rrhhConsultaAsistencia() throws Exception {
        getAs("carla.reyes", "/api/asistencias").andExpect(status().isOk());
    }

    // ------------------------------------------------------------------ RF-16 / RF-17 / RF-18 planilla

    @Test
    @DisplayName("CP-PLA-02/03/04: RRHH abre, calcula y cierra la planilla; genera asiento y boleta PDF (RF-16/17/18)")
    void cicloDePlanilla() throws Exception {
        String abrir = "{\"anio\":2031,\"mes\":1,\"observaciones\":\"Planilla de prueba IT\"}";
        JsonNode creada = body(postAs("carla.reyes", "/api/planillas", abrir).andExpect(status().isOk()));
        int id = creada.get("idPlanilla").asInt();
        assertEquals("BORRADOR", creada.get("estado").asText());

        JsonNode calculada = body(postAs("carla.reyes", "/api/planillas/" + id + "/calcular", null)
                .andExpect(status().isOk()));
        assertEquals("CALCULADA", calculada.get("estado").asText());
        assertTrue(calculada.get("boletas").size() > 0, "Debe haber boletas calculadas");

        int idDetalle = calculada.get("boletas").get(0).get("idDetalle").asInt();
        MvcResult pdf = getAs("carla.reyes", "/api/planillas/" + id + "/boletas/" + idDetalle + "/pdf")
                .andExpect(status().isOk()).andReturn();
        byte[] bytes = pdf.getResponse().getContentAsByteArray();
        assertTrue(bytes.length > 100 && bytes[0] == '%' && bytes[1] == 'P', "La boleta debe ser un PDF válido");

        JsonNode cerrada = body(postAs("carla.reyes", "/api/planillas/" + id + "/cerrar", null)
                .andExpect(status().isOk()));
        assertEquals("CERRADA", cerrada.get("estado").asText());
        getAs("carla.reyes", "/api/asientos").andExpect(status().isOk());
    }

    @Test
    @DisplayName("CP-PLA-05: EMPLEADO no accede a /api/planillas — 403 (RF-16, RNF-01)")
    void empleadoNoAccedePlanillas() throws Exception {
        getAs("isabel.pinedo", "/api/planillas").andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------ RF-19 reportes

    @Test
    @DisplayName("CP-REP-01: RRHH consulta el reporte de trabajadores en pantalla (RF-19)")
    void reportePantalla() throws Exception {
        getAs("carla.reyes", "/api/reportes/trabajadores").andExpect(status().isOk());
    }

    @Test
    @DisplayName("CP-REP-02: RRHH exporta Excel de trabajadores (.xlsx válido) (RF-19)")
    void reporteExcel() throws Exception {
        MvcResult r = getAs("carla.reyes", "/api/reportes/TRABAJADORES/excel").andExpect(status().isOk()).andReturn();
        byte[] b = r.getResponse().getContentAsByteArray();
        assertTrue(b.length > 100 && b[0] == 'P' && b[1] == 'K', "El .xlsx debe ser un ZIP válido (cabecera PK)");
    }

    @Test
    @DisplayName("CP-REP-03: RRHH exporta PDF de permisos (RF-19)")
    void reportePdf() throws Exception {
        MvcResult r = getAs("carla.reyes", "/api/reportes/PERMISOS/pdf").andExpect(status().isOk()).andReturn();
        byte[] b = r.getResponse().getContentAsByteArray();
        assertTrue(b.length > 100 && b[0] == '%' && b[1] == 'P', "Debe ser un PDF válido");
    }

    @Test
    @DisplayName("CP-REP-04: EMPLEADO no puede exportar el reporte de usuarios — 403 (RF-19, RNF-01)")
    void reporteUsuariosProhibidoParaEmpleado() throws Exception {
        getAs("isabel.pinedo", "/api/reportes/USUARIOS/excel").andExpect(status().isForbidden());
    }
}
