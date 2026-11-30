package pe.andina.rrhh.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.Cargo;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.enums.EstadoEmpleado;
import pe.andina.rrhh.domain.model.enums.NivelJerarquico;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * CP-ORG-01..04 — RF-08: organigrama, nivel jerárquico y prevención de ciclos de jefatura.
 */
@DisplayName("RF-08 — OrganigramaReglas")
class OrganigramaReglasTest {

    private final OrganigramaReglas reglas = new OrganigramaReglas();

    private Empleado empleado(int id, String cargo, EstadoEmpleado estado, Empleado jefe) {
        Empleado e = new Empleado();
        e.setIdEmpleado(id);
        Cargo c = new Cargo();
        c.setNombre(cargo);
        e.setCargo(c);
        e.setEstado(estado);
        e.setJefeInmediato(jefe);
        return e;
    }

    @Test
    @DisplayName("CP-ORG-01: el nivel jerárquico se deduce del nombre del cargo")
    void nivelPorCargo() {
        assertEquals(NivelJerarquico.GERENTE_GENERAL,
                reglas.nivelDe(empleado(1, "Gerente General", EstadoEmpleado.ACTIVO, null)));
        assertEquals(NivelJerarquico.JEFE_AREA,
                reglas.nivelDe(empleado(2, "Jefe de Contabilidad", EstadoEmpleado.ACTIVO, null)));
        assertEquals(NivelJerarquico.COLABORADOR,
                reglas.nivelDe(empleado(3, "Analista Contable", EstadoEmpleado.ACTIVO, null)));
    }

    @Test
    @DisplayName("CP-ORG-02: un trabajador no puede ser su propio jefe")
    void propioJefe() {
        Empleado e = empleado(1, "Analista", EstadoEmpleado.ACTIVO, null);
        assertThrows(DomainException.class, () -> reglas.validarNuevaJefatura(e, e, List.of(e)));
    }

    @Test
    @DisplayName("CP-ORG-03: no se permite reportar a un subordinado (ciclo)")
    void cicloDeJefatura() {
        Empleado gerente = empleado(1, "Gerente General", EstadoEmpleado.ACTIVO, null);
        Empleado jefe = empleado(2, "Jefe de RRHH", EstadoEmpleado.ACTIVO, gerente);
        Empleado analista = empleado(3, "Analista", EstadoEmpleado.ACTIVO, jefe);
        // El gerente intenta reportar al analista, que ya depende de él.
        DomainException ex = assertThrows(DomainException.class,
                () -> reglas.validarNuevaJefatura(gerente, analista, List.of(gerente, jefe, analista)));
        assertEquals(DomainException.Code.BAD_REQUEST, ex.getCode());
    }

    @Test
    @DisplayName("CP-ORG-04: el jefe inmediato debe estar activo; una jefatura válida se acepta")
    void jefeActivo() {
        Empleado gerente = empleado(1, "Gerente General", EstadoEmpleado.ACTIVO, null);
        Empleado cesado = empleado(2, "Jefe de RRHH", EstadoEmpleado.CESADO, gerente);
        Empleado analista = empleado(3, "Analista", EstadoEmpleado.ACTIVO, gerente);
        assertThrows(DomainException.class,
                () -> reglas.validarNuevaJefatura(analista, cesado, List.of(gerente, cesado, analista)));
        assertDoesNotThrow(() -> reglas.validarNuevaJefatura(analista, gerente, List.of(gerente, analista)));
    }
}
