package pe.andina.rrhh.application.dto;

import java.util.List;

public record MenuGrupoResponse(
        String grupo,
        List<MenuItemResponse> items
) {}
