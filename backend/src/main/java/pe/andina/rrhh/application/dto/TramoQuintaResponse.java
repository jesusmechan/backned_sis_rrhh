package pe.andina.rrhh.application.dto;

import java.math.BigDecimal;

public record TramoQuintaResponse(Integer idTramo, Integer orden, BigDecimal hastaUit, BigDecimal tasa, Boolean activo) {}
