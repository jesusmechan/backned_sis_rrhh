package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoConvocatoria;

import java.time.LocalDate;

public record ConvocatoriaResponse(
        Integer idConvocatoria,
        String codigo,
        String puesto,
        Integer idArea,
        String area,
        Integer vacantes,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String descripcion,
        EstadoConvocatoria estado,
        long postulantes
) {}
