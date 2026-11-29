package pe.andina.rrhh.application.dto;

import java.time.OffsetDateTime;

public record HistorialResponse(
        Integer idHistorial,
        String accion,
        String estadoAnterior,
        String estadoNuevo,
        String usuario,
        String comentario,
        OffsetDateTime fechaHora
) {}
