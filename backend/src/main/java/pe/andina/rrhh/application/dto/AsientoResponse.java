package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoAsiento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AsientoResponse(
        Integer idAsiento,
        String codigo,
        Integer idPlanilla,
        String periodoPlanilla,
        LocalDate fecha,
        String glosa,
        EstadoAsiento estado,
        BigDecimal totalDebe,
        BigDecimal totalHaber,
        List<AsientoLineaResponse> lineas
) {}
