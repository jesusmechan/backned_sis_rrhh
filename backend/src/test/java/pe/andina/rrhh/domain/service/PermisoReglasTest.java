package pe.andina.rrhh.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.andina.rrhh.application.dto.PermisoRequest;
import pe.andina.rrhh.application.port.in.ContratoUseCase;
import pe.andina.rrhh.application.port.out.ParametroPort;
import pe.andina.rrhh.application.port.out.SolicitudPermisoPort;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.SolicitudPermiso;
import pe.andina.rrhh.domain.model.TipoPermiso;
import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CP-PER-U01..U06 — RF-10: reglas de validación al solicitar un permiso.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RF-10 — PermisoReglas (validaciones de permisos)")
class PermisoReglasTest {

    @Mock
    private SolicitudPermisoPort repositorio;
    @Mock
    private ContratoUseCase contratoService;
    @Mock
    private ParametroPort parametros;

    private PermisoReglas reglas;
    private Empleado empleado;
    private TipoPermiso particular;

    @BeforeEach
    void setUp() {
        lenient().when(parametros.entero("motivo_min_caracteres")).thenReturn(5);
        lenient().when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(anyInt())).thenReturn(List.of());
        reglas = new PermisoReglas(repositorio, contratoService, parametros);
        empleado = new Empleado();
        empleado.setIdEmpleado(3);
        particular = new TipoPermiso();
        particular.setCodigo("PARTICULAR");
        particular.setEsVacaciones(false);
    }

    private PermisoRequest request(LocalDate ini, LocalDate fin, LocalTime hi, LocalTime hf, String motivo) {
        return new PermisoRequest(3, 1, ini, fin, hi, hf, motivo);
    }

    private SolicitudPermiso existente(LocalDate ini, LocalDate fin, EstadoSolicitud estado) {
        SolicitudPermiso s = new SolicitudPermiso();
        s.setEmpleado(empleado);
        s.setFechaInicio(ini);
        s.setFechaFin(fin);
        s.setEstado(estado);
        return s;
    }

    @Test
    @DisplayName("CP-PER-U01: permiso de un día completo con motivo válido se acepta")
    void permisoValido() {
        LocalDate dia = LocalDate.of(2026, 12, 10);
        assertDoesNotThrow(() -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, null, null, "Trámite personal")));
    }

    @Test
    @DisplayName("CP-PER-U02: indicar solo una de las dos horas es inválido")
    void horasIncompletas() {
        LocalDate dia = LocalDate.of(2026, 12, 10);
        DomainException ex = assertThrows(DomainException.class, () -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, LocalTime.of(9, 0), null, "Trámite personal")));
        assertEquals(DomainException.Code.BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("CP-PER-U03: la hora de fin debe ser posterior a la de inicio")
    void horaFinAnterior() {
        LocalDate dia = LocalDate.of(2026, 12, 10);
        assertThrows(DomainException.class, () -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, LocalTime.of(12, 0), LocalTime.of(10, 0), "Trámite personal")));
    }

    @Test
    @DisplayName("CP-PER-U04: el motivo debe cumplir el mínimo de caracteres configurado")
    void motivoCorto() {
        LocalDate dia = LocalDate.of(2026, 12, 10);
        assertThrows(DomainException.class, () -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, null, null, "ok")));
    }

    @Test
    @DisplayName("CP-PER-U05: un permiso que se cruza con otro pendiente responde 409")
    void traslapo() {
        when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(3)).thenReturn(List.of(
                existente(LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 11), EstadoSolicitud.PENDIENTE)));
        LocalDate dia = LocalDate.of(2026, 12, 10);
        DomainException ex = assertThrows(DomainException.class, () -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, null, null, "Trámite personal")));
        assertEquals(DomainException.Code.CONFLICT, ex.getCode());
    }

    @Test
    @DisplayName("CP-PER-U06: un permiso rechazado no bloquea nuevas solicitudes en las mismas fechas")
    void rechazadoNoBloquea() {
        when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(3)).thenReturn(List.of(
                existente(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), EstadoSolicitud.RECHAZADO)));
        LocalDate dia = LocalDate.of(2026, 12, 10);
        assertDoesNotThrow(() -> reglas.validarAlCrear(empleado, particular,
                request(dia, dia, null, null, "Trámite personal")));
    }

    @Test
    @DisplayName("CP-PER-U07: las vacaciones consultan el saldo del contrato")
    void vacacionesValidaSaldo() {
        TipoPermiso vacaciones = new TipoPermiso();
        vacaciones.setCodigo("VACACIONES");
        vacaciones.setEsVacaciones(true);
        LocalDate ini = LocalDate.of(2026, 12, 14);
        LocalDate fin = LocalDate.of(2026, 12, 18);
        reglas.validarAlCrear(empleado, vacaciones, request(ini, fin, null, null, "Vacaciones de fin de año"));
        verify(contratoService).validarVacaciones(empleado, ini, fin);
    }
}
