package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoPostulacion;

public record PostulacionResponse(
        Integer idPostulacion,
        Integer idConvocatoria,
        String convocatoria,
        String nombres,
        String apellidos,
        String nombreCompleto,
        String documento,
        String correo,
        String telefono,
        Integer puntaje,
        EstadoPostulacion estado,
        String observacion
) {}
