package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RolRequest(
        @NotBlank(message = "Indique el código")
        @Pattern(regexp = "^[A-Z][A-Z0-9_-]{1,29}$", message = "El código solo admite mayúsculas, números y guion")
        String codigo,
        @NotBlank(message = "Indique el nombre")
        @Size(max = 80)
        String nombre,
        @Size(max = 250) String descripcion,
        Boolean activo,
        List<Integer> idMenus,
        List<Integer> idPermisos,
        Integer idRolSuplente
) {}
