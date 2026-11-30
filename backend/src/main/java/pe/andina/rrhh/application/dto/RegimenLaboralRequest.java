package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegimenLaboralRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 250) String descripcion,
        @NotNull @DecimalMin("0") @DecimalMax("9.9999") BigDecimal factorGratificacion,
        @NotNull @DecimalMin("0") @DecimalMax("9.9999") BigDecimal factorCts,
        Boolean aplicaEssalud,
        Boolean porDefecto,
        @Min(0) @Max(9999) Integer orden,
        Boolean activo
) {}
