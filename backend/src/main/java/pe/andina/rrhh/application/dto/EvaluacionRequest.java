package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EvaluacionRequest(
        @NotNull Integer idEmpleado,
        @NotBlank @Size(max = 20) String periodo,
        LocalDate fecha,
        @NotNull Integer puntualidad,
        @NotNull Integer calidad,
        @NotNull Integer cooperacion,
        @NotNull Integer iniciativa,
        @Size(max = 400) String comentario
) {}
