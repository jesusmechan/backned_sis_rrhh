package pe.andina.rrhh.application.dto;

public record TipoPermisoItem(Integer id, String codigo, String nombre, boolean esVacaciones,
                              boolean requiereSustento, boolean justificaAsistencia) {}
