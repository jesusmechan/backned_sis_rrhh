package pe.andina.rrhh.application.dto;

public record CatalogoValorItem(String codigo, String nombre, String tono, Integer orden, boolean porDefecto,
                                String regla, String mensajeRegla) {}
