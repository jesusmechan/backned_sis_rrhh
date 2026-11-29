package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import pe.andina.rrhh.domain.model.enums.AccionNoConforme;
import pe.andina.rrhh.domain.model.enums.TipoActividad;
import pe.andina.rrhh.domain.model.enums.TipoAprobador;

public record FlujoPasoRequest(
        @NotNull Integer numeroPaso,
        @NotBlank(message = "Indique el nombre del paso")
        @Pattern(regexp = "^[\\p{L}0-9 ._-]{2,80}$", message = "El nombre del paso solo admite letras y números")
        String nombrePaso,
        @NotNull TipoAprobador tipoAprobador,
        Integer idRol,
        Integer idUsuario,
        Boolean esObligatorio,
        Boolean requiereAdjunto,
        TipoActividad tipoActividad,
        AccionNoConforme accionNoConforme,
        Integer numeroPasoDevolver,
        String rol,
        String usuario
) {}
