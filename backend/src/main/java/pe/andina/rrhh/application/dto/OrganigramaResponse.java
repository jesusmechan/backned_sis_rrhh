package pe.andina.rrhh.application.dto;

import java.util.List;

public record OrganigramaResponse(
        int totalActivos,
        int totalNodos,
        List<OrganigramaNodoResponse> raices
) {}
