package pe.andina.rrhh.application.dto;

import java.time.LocalTime;

public record HorarioResponse(
        Integer idHorario,
        String nombre,
        LocalTime horaIngreso,
        LocalTime horaSalida,
        Integer minutosRefrigerio,
        Boolean activo
) {}
