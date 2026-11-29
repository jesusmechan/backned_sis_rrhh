package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotNull;

import pe.andina.rrhh.domain.model.enums.TipoMarcacion;

import java.time.OffsetDateTime;

public record MarcacionRequest(
        Integer idEmpleado,
        @NotNull TipoMarcacion tipo,
        OffsetDateTime fechaHora,
        String origen,
        String observacion
) {}
