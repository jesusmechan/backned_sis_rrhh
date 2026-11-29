package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

public record HoraExtraResponse(
        Integer idSolicitudHoraExtra,
        Integer idEmpleado,
        String empleado,
        String flujo,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        BigDecimal cantidadHoras,
        String motivo,
        EstadoSolicitud estado,
        OffsetDateTime fechaCreacion,
        List<PasoResponse> pasos
) {}
