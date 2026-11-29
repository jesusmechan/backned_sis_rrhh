package pe.andina.rrhh.application.dto;

public record AdjuntoArchivo(
        String nombreOriginal,
        String contentType,
        byte[] contenido
) {}
