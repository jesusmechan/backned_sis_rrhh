package pe.andina.rrhh.application.dto;

import java.util.List;

/** Vista por área: jefe de área + colaboradores. */
public record OrganigramaAreaResponse(
        Integer idArea,
        String area,
        OrganigramaNodoResponse jefeArea,
        List<OrganigramaNodoResponse> colaboradores
) {}
