package pe.andina.rrhh.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.andina.rrhh.application.dto.HoraExtraRequest;
import pe.andina.rrhh.application.port.out.ParametroPort;
import pe.andina.rrhh.application.port.out.SolicitudHoraExtraPort;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.SolicitudHoraExtra;
import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * CP-HE-01..05 — RF-11: reglas de validación al solicitar horas extras (mínimos, máximos y topes).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RF-11 — HoraExtraReglas (validaciones de horas extras)")
class HoraExtraReglasTest {

    private static final LocalDate MIERCOLES = LocalDate.of(2026, 11, 25);

    @Mock
    private SolicitudHoraExtraPort repositorio;
    @Mock
    private ParametroPort parametros;

    private HoraExtraReglas reglas;
    private Empleado empleado;

    @BeforeEach
    void setUp() {
        lenient().when(parametros.decimal("hora_extra_min_solicitud")).thenReturn(new BigDecimal("0.5"));
        lenient().when(parametros.decimal("hora_extra_max_solicitud")).thenReturn(new BigDecimal("4"));
        lenient().when(parametros.decimal("max_horas_extras_diarias")).thenReturn(new BigDecimal("4"));
        lenient().when(parametros.decimal("max_horas_extras_semanales")).thenReturn(new BigDecimal("10"));
        lenient().when(parametros.entero("motivo_min_caracteres")).thenReturn(5);
        lenient().when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(anyInt())).thenReturn(List.of());
        reglas = new HoraExtraReglas(repositorio, parametros);
        empleado = new Empleado();
        empleado.setIdEmpleado(3);
    }

    private HoraExtraRequest request(String horas, String motivo) {
        return new HoraExtraRequest(3, MIERCOLES, LocalTime.of(18, 0), LocalTime.of(20, 0),
                new BigDecimal(horas), motivo);
    }

    private SolicitudHoraExtra existente(LocalDate fecha, String horas, EstadoSolicitud estado) {
        SolicitudHoraExtra s = new SolicitudHoraExtra();
        s.setEmpleado(empleado);
        s.setFecha(fecha);
        s.setCantidadHoras(new BigDecimal(horas));
        s.setEstado(estado);
        return s;
    }

    @Test
    @DisplayName("CP-HE-01: solicitud válida de 2 horas se acepta")
    void solicitudValida() {
        assertDoesNotThrow(() -> reglas.validarAlCrear(empleado, request("2", "Cierre contable mensual")));
    }

    @Test
    @DisplayName("CP-HE-02: menos del mínimo configurado se rechaza con 400")
    void menorAlMinimo() {
        DomainException ex = assertThrows(DomainException.class,
                () -> reglas.validarAlCrear(empleado, request("0.25", "Cierre contable mensual")));
        assertEquals(DomainException.Code.BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("CP-HE-03: más del máximo por solicitud se rechaza con 400")
    void mayorAlMaximo() {
        assertThrows(DomainException.class,
                () -> reglas.validarAlCrear(empleado, request("5", "Cierre contable mensual")));
    }

    @Test
    @DisplayName("CP-HE-04: motivo demasiado corto se rechaza")
    void motivoCorto() {
        assertThrows(DomainException.class, () -> reglas.validarAlCrear(empleado, request("2", "ok")));
    }

    @Test
    @DisplayName("CP-HE-05: el tope semanal suma pendientes y aprobadas, ignorando rechazadas")
    void topeSemanal() {
        when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(3)).thenReturn(List.of(
                existente(LocalDate.of(2026, 11, 23), "4", EstadoSolicitud.APROBADO),
                existente(LocalDate.of(2026, 11, 24), "4", EstadoSolicitud.PENDIENTE),
                existente(LocalDate.of(2026, 11, 26), "4", EstadoSolicitud.RECHAZADO)));
        // 8 h vigentes en la semana + 3 h nuevas = 11 h > 10 h
        assertThrows(DomainException.class,
                () -> reglas.validarAlCrear(empleado, request("3", "Cierre contable mensual")));
        // 8 h vigentes + 2 h nuevas = 10 h (permitido)
        assertDoesNotThrow(() -> reglas.validarAlCrear(empleado, request("2", "Cierre contable mensual")));
    }

    @Test
    @DisplayName("CP-HE-06: el tope diario suma las horas del mismo día")
    void topeDiario() {
        when(repositorio.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(3)).thenReturn(List.of(
                existente(MIERCOLES, "3", EstadoSolicitud.PENDIENTE)));
        assertThrows(DomainException.class,
                () -> reglas.validarAlCrear(empleado, request("2", "Cierre contable mensual")));
    }
}
