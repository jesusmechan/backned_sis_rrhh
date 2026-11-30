package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CuentaRequest(
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 80) String nombre,
        @NotBlank @Size(max = 40) String uso,
        @Size(max = 12) String naturaleza,
        Boolean activo
) {}
