package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CargoRequest(
        @NotBlank @Size(max = 80) String nombre,
        @Size(max = 250) String descripcion,
        Boolean activo
) {}
