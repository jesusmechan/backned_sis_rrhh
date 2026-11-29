package pe.andina.rrhh.application.dto;

import java.math.BigDecimal;

public record PlanillaDetalleResponse(
        Integer idDetalle,
        Integer idEmpleado,
        String empleado,
        String modalidad,
        String regimenPensionario,
        String regimenLaboral,
        BigDecimal remuneracionBasica,
        BigDecimal asignacionFamiliar,
        BigDecimal horasExtras,
        BigDecimal montoHorasExtras,
        BigDecimal diasComputados,
        BigDecimal diasNoLaborados,
        BigDecimal descuentoAusencias,
        BigDecimal onp,
        BigDecimal afpAporte,
        BigDecimal afpComision,
        BigDecimal afpSeguro,
        BigDecimal afpTotal,
        BigDecimal quintaCategoria,
        BigDecimal essalud,
        BigDecimal bruto,
        BigDecimal neto,
        BigDecimal gratificacionProyectada,
        BigDecimal ctsProyectado
) {}
