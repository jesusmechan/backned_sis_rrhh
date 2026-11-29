package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TramoQuintaRequest(
        @NotNull @Min(1) Integer orden,
        @DecimalMin(value = "0", inclusive = false) BigDecimal hastaUit,
        @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal tasa,
        Boolean activo
) {}
