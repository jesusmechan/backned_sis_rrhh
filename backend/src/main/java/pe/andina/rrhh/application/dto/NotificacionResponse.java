package pe.andina.rrhh.application.dto;

import java.time.OffsetDateTime;

public record NotificacionResponse(
        Integer idNotificacion,
        String tipo,
        String titulo,
        String mensaje,
        String ruta,
        String tipoSolicitud,
        Integer idSolicitud,
        Integer idPaso,
        Boolean leida,
        OffsetDateTime fechaCreacion
) {}
