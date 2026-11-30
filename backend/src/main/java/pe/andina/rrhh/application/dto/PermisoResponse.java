package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

public record PermisoResponse(
        Integer idSolicitudPermiso,
        Integer idEmpleado,
        String empleado,
        Integer idTipoPermiso,
        String tipoPermiso,
        String codigoTipoPermiso,
        boolean requiereSustento,
        boolean justificaAsistencia,
        boolean requiereCanjeCitt,
        String flujo,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        LocalTime horaInicio,
        LocalTime horaFin,
        String motivo,
        EstadoSolicitud estado,
        OffsetDateTime fechaCreacion,
        int cantidadAdjuntos,
        List<PasoResponse> pasos
) {}
