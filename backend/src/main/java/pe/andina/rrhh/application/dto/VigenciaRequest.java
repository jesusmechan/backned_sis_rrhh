package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VigenciaRequest(
        @NotBlank @Size(max = 80) String clave,
        @NotBlank @Size(max = 200) String valor,
        @NotNull LocalDate vigenteDesde,
        @Size(max = 300) String descripcion
) {}
