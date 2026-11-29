package pe.andina.rrhh.application.dto;

import java.math.BigDecimal;

public record RegimenLaboralResponse(
        String codigo, String nombre, String descripcion, BigDecimal factorGratificacion, BigDecimal factorCts,
        Boolean aplicaEssalud, Boolean porDefecto, Integer orden, Boolean activo
) {}
