package pe.andina.rrhh.application.dto;

import java.time.OffsetDateTime;

public record AuditoriaResponse(
        Long idAuditoria,
        String usuario,
        String accion,
        String entidad,
        Integer idEntidad,
        String detalle,
        OffsetDateTime fechaHora
) {}
