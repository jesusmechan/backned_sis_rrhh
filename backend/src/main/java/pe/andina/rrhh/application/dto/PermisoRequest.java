package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record PermisoRequest(
        Integer idEmpleado,
        @NotNull(message = "Seleccione el tipo de permiso") Integer idTipoPermiso,
        @NotNull(message = "Indique la fecha de inicio") LocalDate fechaInicio,
        @NotNull(message = "Indique la fecha de fin") LocalDate fechaFin,
        LocalTime horaInicio,
        LocalTime horaFin,
        @NotBlank(message = "Indique el motivo")
        @Size(max = 400, message = "El motivo no puede superar 400 caracteres")
        String motivo
) {}
