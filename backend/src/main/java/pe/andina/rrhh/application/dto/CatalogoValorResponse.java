package pe.andina.rrhh.application.dto;

public record CatalogoValorResponse(
        Integer idValor, String tipo, String tipoNombre, boolean tipoExtensible,
        String codigo, String nombre, String tono, Integer orden, Boolean porDefecto,
        String regla, String mensajeRegla, Boolean activo
) {}
