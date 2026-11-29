package pe.andina.rrhh.application.dto;

public record MenuItemResponse(
        String codigo,
        String etiqueta,
        String ruta,
        String icono,
        String descripcion
) {}
