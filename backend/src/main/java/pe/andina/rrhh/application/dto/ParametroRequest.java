package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ParametroRequest(
        @NotBlank @Size(max = 80) String clave,
        @NotBlank @Size(max = 200) String valor,
        @Size(max = 300) String descripcion,
        @Pattern(regexp = "^(PUBLICO|SESION|PRIVADO)?$", message = "Ámbito no válido") String ambito
) {}
