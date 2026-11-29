package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReasignarOrganigramaRequest(
        @NotEmpty(message = "Indique al menos un colaborador")
        List<@NotNull Integer> idsEmpleado,
        Integer idNuevoJefe
) {}
