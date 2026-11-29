package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AfpRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 80) String nombre,
        @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal tasaComision,
        @Min(0) @Max(9999) Integer orden,
        Boolean activo
) {}
