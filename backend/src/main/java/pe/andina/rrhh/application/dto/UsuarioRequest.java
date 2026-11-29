package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        Integer idEmpleado,
        @NotNull(message = "Seleccione el perfil") Integer idRol,
        @NotBlank(message = "Indique el usuario")
        @Pattern(regexp = "^[a-z][a-z0-9._]{2,59}$", message = "El usuario solo admite minúsculas, números, punto o guion bajo")
        String nombreUsuario,
        @NotBlank(message = "Indique el correo")
        @Email(message = "Indique un correo válido")
        String correo,
        @Size(max = 80, message = "La contraseña no puede superar 80 caracteres")
        String password,
        Boolean activo
) {}
