package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlanillaRequest(
        @NotNull @Min(2020) @Max(2100) Integer anio,
        @NotNull @Min(1) @Max(12) Integer mes,
        @Size(max = 400) String observaciones
) {}
