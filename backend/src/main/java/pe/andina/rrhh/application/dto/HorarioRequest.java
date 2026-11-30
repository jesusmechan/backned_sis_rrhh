package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record HorarioRequest(
        @NotBlank @Size(max = 80) String nombre,
        @NotNull LocalTime horaIngreso,
        @NotNull LocalTime horaSalida,
        @Min(0) @Max(180) Integer minutosRefrigerio,
        Boolean activo
) {}
