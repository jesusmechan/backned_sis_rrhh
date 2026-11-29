package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.TipoOrigenFlujo;

import java.util.List;

public record FlujoResponse(
        Integer idConfiguracion,
        String codigo,
        String nombre,
        TipoOrigenFlujo tipoOrigen,
        Integer idTipoPermiso,
        String tipoPermiso,
        String descripcion,
        Boolean activo,
        List<FlujoPasoRequest> pasos
) {}
