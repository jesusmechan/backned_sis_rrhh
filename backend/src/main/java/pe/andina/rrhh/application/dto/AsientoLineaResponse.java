package pe.andina.rrhh.application.dto;

import java.math.BigDecimal;

public record AsientoLineaResponse(
        Integer idLinea,
        String cuenta,
        String nombreCuenta,
        BigDecimal debe,
        BigDecimal haber
) {}
