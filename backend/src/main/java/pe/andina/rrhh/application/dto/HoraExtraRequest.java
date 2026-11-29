package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record HoraExtraRequest(
        Integer idEmpleado,
        @NotNull(message = "Indique la fecha") LocalDate fecha,
        @NotNull(message = "Indique la hora de inicio") LocalTime horaInicio,
        @NotNull(message = "Indique la hora de fin") LocalTime horaFin,
        @NotNull(message = "Indique la cantidad de horas")
        BigDecimal cantidadHoras,
        @NotBlank(message = "Indique el motivo")
        @Size(max = 400, message = "El motivo no puede superar 400 caracteres")
        String motivo
) {}
