package pe.andina.rrhh.application.dto;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Integer idUsuario,
        String nombreUsuario,
        String correo,
        Boolean activo,
        OffsetDateTime ultimoAcceso,
        Integer idRol,
        String rol,
        String perfil,
        Integer idEmpleado,
        String nombreCompleto
) {}
