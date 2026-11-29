package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoPlanilla;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record PlanillaResponse(
        Integer idPlanilla,
        Integer anio,
        Integer mes,
        String periodo,
        EstadoPlanilla estado,
        BigDecimal totalBruto,
        BigDecimal totalDescuentos,
        BigDecimal totalAportes,
        BigDecimal totalNeto,
        String observaciones,
        OffsetDateTime fechaCalculo,
        OffsetDateTime fechaCierre,
        List<PlanillaDetalleResponse> boletas
) {}
