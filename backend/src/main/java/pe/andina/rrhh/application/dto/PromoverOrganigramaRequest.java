package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotNull;

public record PromoverOrganigramaRequest(
        @NotNull(message = "Indique el colaborador a promover")
        Integer idEmpleado,
        @NotNull(message = "Indique el cargo destino")
        Integer idCargoNuevo,
        Integer idArea,
        Integer idNuevoJefeDelPromovido,
        /** Si es true, los reportes del jefe saliente pasan al promovido. */
        Boolean asumirEquipoDelJefeActual,
        /** Si se informa, ese jefe deja de ser jefe de área (pasa a reportar al promovido o a idNuevoJefeDelSaliente). */
        Integer idJefeSaliente,
        Integer idNuevoJefeDelSaliente
) {}
