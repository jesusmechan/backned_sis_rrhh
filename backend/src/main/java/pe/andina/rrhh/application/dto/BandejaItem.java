package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.TipoAprobador;

import java.time.OffsetDateTime;

public record BandejaItem(
        Integer idPasoSolicitud,
        String tipoSolicitud,
        Integer idSolicitud,
        String solicitante,
        String tipoTramite,
        Integer numeroPaso,
        String nombrePaso,
        TipoAprobador tipoAprobador,
        String motivo,
        OffsetDateTime fechaInicio,
        String estadoSolicitud,
        boolean puedeDecidir
) {}
