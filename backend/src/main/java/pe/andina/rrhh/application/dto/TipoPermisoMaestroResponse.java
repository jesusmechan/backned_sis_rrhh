package pe.andina.rrhh.application.dto;

public record TipoPermisoMaestroResponse(
        Integer idTipoPermiso,
        String codigo,
        String nombre,
        Boolean requiereSustento,
        Boolean esVacaciones,
        Boolean justificaAsistencia,
        Boolean activo
) {}
