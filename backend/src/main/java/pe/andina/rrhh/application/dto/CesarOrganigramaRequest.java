package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CesarOrganigramaRequest(
        @NotNull(message = "Indique el empleado a cesar")
        Integer idEmpleado,
        LocalDate fechaCese,
        /**
         * Obligatorio si el cesado tiene reportes activos: nuevo jefe de esos reportes.
         * Suele ser un colaborador promovido o el subgerente/gerente.
         */
        Integer idNuevoJefeDeReportes,
        /** Si se informa junto con idCargoNuevo, primero se promueve a ese colaborador y luego se cede el equipo. */
        Integer idSucesor,
        Integer idCargoSucesor
) {}
