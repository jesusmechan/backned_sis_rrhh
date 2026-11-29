package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TipoPermisoRequest(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 80) String nombre,
        Boolean requiereSustento,
        Boolean esVacaciones,
        Boolean justificaAsistencia,
        Boolean activo
) {}
