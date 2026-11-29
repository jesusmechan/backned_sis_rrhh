package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.ModalidadContrato;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VacacionSaldoResponse(
        Integer idEmpleado,
        String empleado,
        ModalidadContrato modalidad,
        LocalDate fechaInicioAcumulacion,
        int mesesCompletos,
        BigDecimal tasaMensual,
        BigDecimal diasGanados,
        BigDecimal diasUsados,
        BigDecimal diasDisponibles
) {}
