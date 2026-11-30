package pe.andina.rrhh.application.dto;

import java.util.List;

public record MenuAdminResponse(
        Integer idMenu,
        String codigo,
        String etiqueta,
        String ruta,
        String icono,
        String grupo,
        String descripcion,
        Integer orden,
        Boolean activo,
        boolean esSistema,
        List<Integer> idPerfiles,
        List<String> perfiles
) {}
