package pe.andina.rrhh.application.dto;

public record NotificacionEvento(
        NotificacionResponse notificacion,
        long noLeidas
) {}
