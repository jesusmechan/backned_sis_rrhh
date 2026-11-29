package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.AccionNoConforme;
import pe.andina.rrhh.domain.model.enums.EstadoPasoAprobacion;
import pe.andina.rrhh.domain.model.enums.TipoActividad;
import pe.andina.rrhh.domain.model.enums.TipoAprobador;

import java.time.OffsetDateTime;

public record PasoResponse(
        Integer idPasoSolicitud,
        Integer numeroPaso,
        String nombrePaso,
        TipoAprobador tipoAprobador,
        String rol,
        String usuarioAsignado,
        boolean requiereAdjunto,
        TipoActividad tipoActividad,
        AccionNoConforme accionNoConforme,
        Integer numeroPasoDevolver,
        EstadoPasoAprobacion estado,
        String usuarioDecision,
        OffsetDateTime fechaInicio,
        OffsetDateTime fechaDecision,
        String comentario
) {}
