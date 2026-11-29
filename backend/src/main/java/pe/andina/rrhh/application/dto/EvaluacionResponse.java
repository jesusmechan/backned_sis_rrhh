package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoEvaluacion;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EvaluacionResponse(
        Integer idEvaluacion,
        Integer idEmpleado,
        String empleado,
        String evaluador,
        String periodo,
        LocalDate fecha,
        Integer puntualidad,
        Integer calidad,
        Integer cooperacion,
        Integer iniciativa,
        BigDecimal promedio,
        String comentario,
        EstadoEvaluacion estado
) {}
