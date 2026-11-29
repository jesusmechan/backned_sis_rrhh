package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CatalogoValorRequest(
        @NotBlank @Size(max = 40) String tipo,
        @NotBlank @Size(max = 40) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        @Pattern(regexp = "^(ok|warn|danger|info|neutral|muted)?$", message = "Color no válido") String tono,
        @Min(0) @Max(9999) Integer orden,
        Boolean porDefecto,
        @Size(max = 200) String regla,
        @Size(max = 200) String mensajeRegla,
        Boolean activo
) {}
