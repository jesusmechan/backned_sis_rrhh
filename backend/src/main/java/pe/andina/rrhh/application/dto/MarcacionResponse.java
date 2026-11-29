package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.TipoMarcacion;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record MarcacionResponse(
        Integer idMarcacion,
        Integer idEmpleado,
        String empleado,
        TipoMarcacion tipo,
        OffsetDateTime fechaHora,
        LocalDate fecha,
        String origen,
        String observacion
) {}
