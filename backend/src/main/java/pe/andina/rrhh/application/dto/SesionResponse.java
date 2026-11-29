package pe.andina.rrhh.application.dto;

import java.util.List;

public record SesionResponse(
        Integer idUsuario,
        String nombreUsuario,
        String correo,
        String rol,
        String perfil,
        Integer idRol,
        Integer idEmpleado,
        String nombreCompleto,
        List<String> permisos,
        List<MenuGrupoResponse> menu
) {}
