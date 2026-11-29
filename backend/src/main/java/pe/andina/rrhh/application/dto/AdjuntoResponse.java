package pe.andina.rrhh.application.dto;

import java.time.OffsetDateTime;

public record AdjuntoResponse(
        Integer idAdjunto,
        Integer idPasoSolicitud,
        String nombreOriginal,
        String contentType,
        Integer tamanioBytes,
        String usuarioCarga,
        OffsetDateTime fechaCarga
) {}
