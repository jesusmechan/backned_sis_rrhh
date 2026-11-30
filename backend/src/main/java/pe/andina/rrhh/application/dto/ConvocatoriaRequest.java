package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import pe.andina.rrhh.domain.model.enums.EstadoConvocatoria;

import java.time.LocalDate;

public record ConvocatoriaRequest(
        @NotBlank @Size(max = 120) String puesto,
        Integer idArea,
        @Min(1) Integer vacantes,
        @NotNull LocalDate fechaInicio,
        LocalDate fechaFin,
        @Size(max = 400) String descripcion,
        EstadoConvocatoria estado
) {}
