package pe.andina.rrhh.application.dto;

import java.util.List;

public record RolResponse(
        Integer idRol,
        String codigo,
        String nombre,
        String descripcion,
        Boolean activo,
        boolean esSistema,
        Integer idRolSuplente,
        String rolSuplente,
        int usuarios,
        List<Integer> idMenus,
        List<String> menus,
        List<Integer> idPermisos,
        List<String> permisos
) {}
