package pe.andina.rrhh.application.dto;

import java.math.BigDecimal;

public record AfpResponse(String codigo, String nombre, BigDecimal tasaComision, Integer orden, Boolean activo) {}
