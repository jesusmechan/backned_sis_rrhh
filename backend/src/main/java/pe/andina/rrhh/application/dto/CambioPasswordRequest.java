package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordRequest(
        @NotBlank(message = "Indique la contraseña actual") String actual,
        @NotBlank(message = "Indique la nueva contraseña")
        @Size(max = 80, message = "La nueva contraseña no puede superar 80 caracteres")
        String nueva
) {}
