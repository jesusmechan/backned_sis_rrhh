package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoEmpleado;
import pe.andina.rrhh.domain.model.enums.NivelJerarquico;

import java.util.List;

/** Nodo del organigrama (árbol recursivo por jefe inmediato). */
public record OrganigramaNodoResponse(
        Integer idEmpleado,
        String codigoEmpleado,
        String nombreCompleto,
        Integer idArea,
        String area,
        Integer idCargo,
        String cargo,
        NivelJerarquico nivel,
        EstadoEmpleado estado,
        Integer idJefeInmediato,
        String jefeInmediato,
        int cantidadReportes,
        List<OrganigramaNodoResponse> reportes
) {}
