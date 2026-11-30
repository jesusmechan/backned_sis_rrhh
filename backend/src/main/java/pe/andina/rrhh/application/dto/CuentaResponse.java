package pe.andina.rrhh.application.dto;

public record CuentaResponse(
        Integer idCuenta,
        String codigo,
        String nombre,
        String uso,
        String naturaleza,
        Boolean activo
) {}
