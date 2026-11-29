package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotBlank(message = "Indique el comentario")
        @Size(max = 400, message = "El comentario no puede superar 400 caracteres")
        String comentario
) {}
