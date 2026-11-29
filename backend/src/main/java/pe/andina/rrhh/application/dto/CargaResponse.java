package pe.andina.rrhh.application.dto;

import java.util.List;

public record CargaResponse(
        Integer idCarga,
        String nombreArchivo,
        Integer totalFilas,
        Integer filasExitosas,
        Integer filasFallidas,
        String estado,
        String mensaje,
        List<CargaFilaResponse> detalle
) {}
