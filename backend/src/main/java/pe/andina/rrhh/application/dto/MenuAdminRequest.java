package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record MenuAdminRequest(
        @NotBlank(message = "Indique el código")
        @Pattern(regexp = "^[A-Z][A-Z0-9_-]{1,39}$", message = "El código solo admite mayúsculas, números y guion")
        String codigo,
        @NotBlank(message = "Indique la etiqueta")
        @Pattern(regexp = "^[\\p{L}0-9 ._-]{2,80}$", message = "La etiqueta solo admite letras y números")
        String etiqueta,
        @NotBlank(message = "Indique la ruta")
        @Pattern(regexp = "^/[a-z0-9/_-]*$", message = "La ruta debe iniciar con / y usar minúsculas, números, guion o barra")
        String ruta,
        @NotBlank(message = "Seleccione el icono") String icono,
        @NotBlank(message = "Seleccione el grupo") String grupo,
        @Size(max = 200) String descripcion,
        @Min(value = 0, message = "El orden debe ser un número")
        @Max(value = 9999, message = "El orden no puede superar 9999")
        Integer orden,
        Boolean activo,
        List<Integer> idPerfiles
) {}
