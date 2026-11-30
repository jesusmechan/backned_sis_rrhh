package pe.andina.rrhh.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.andina.rrhh.domain.model.Rol;
import pe.andina.rrhh.domain.model.SolicitudPasoAprobacion;
import pe.andina.rrhh.domain.model.Usuario;
import pe.andina.rrhh.domain.model.enums.TipoAprobador;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CP-BAN-01..04 — RF-12: a quién le corresponde cada paso en la bandeja de aprobación.
 */
@DisplayName("RF-12 — BandejaAsignacion (Strategy por tipo de aprobador)")
class BandejaAsignacionTest {

    private static Usuario usuario(int id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        return u;
    }

    private static Rol rol(String codigo, Rol suplente) {
        Rol r = new Rol();
        r.setCodigo(codigo);
        r.setRolSuplente(suplente);
        return r;
    }

    private static SolicitudPasoAprobacion paso(TipoAprobador tipo, Usuario asignado, Rol rol) {
        SolicitudPasoAprobacion p = new SolicitudPasoAprobacion();
        p.setTipoAprobador(tipo);
        p.setUsuarioAsignado(asignado);
        p.setRol(rol);
        return p;
    }

    @Test
    @DisplayName("CP-BAN-01: el paso del jefe inmediato solo aparece al usuario asignado")
    void jefeInmediato() {
        SolicitudPasoAprobacion p = paso(TipoAprobador.JEFE_INMEDIATO, usuario(10), null);
        assertTrue(BandejaAsignacion.corresponde(p, 10, "JEFE"));
        assertFalse(BandejaAsignacion.corresponde(p, 11, "JEFE"));
    }

    @Test
    @DisplayName("CP-BAN-02: el paso por rol corresponde a cualquier usuario con ese perfil")
    void porRol() {
        SolicitudPasoAprobacion p = paso(TipoAprobador.ROL, null, rol("RRHH", null));
        assertTrue(BandejaAsignacion.corresponde(p, 5, "RRHH"));
        assertFalse(BandejaAsignacion.corresponde(p, 5, "EMPLEADO"));
    }

    @Test
    @DisplayName("CP-BAN-03: el perfil suplente también puede atender el paso")
    void rolSuplente() {
        SolicitudPasoAprobacion p = paso(TipoAprobador.ROL, null, rol("GERENCIA", rol("ADMIN", null)));
        assertTrue(BandejaAsignacion.corresponde(p, 1, "ADMIN"));
    }

    @Test
    @DisplayName("CP-BAN-04: datos incompletos nunca asignan el paso")
    void datosIncompletos() {
        assertFalse(BandejaAsignacion.corresponde(null, 1, "RRHH"));
        assertFalse(BandejaAsignacion.corresponde(paso(TipoAprobador.ROL, null, rol("RRHH", null)), null, "RRHH"));
        assertFalse(BandejaAsignacion.corresponde(paso(TipoAprobador.ROL, null, null), 1, "RRHH"));
    }
}
