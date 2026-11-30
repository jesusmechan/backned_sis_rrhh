package pe.andina.rrhh.application.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import pe.andina.rrhh.domain.model.enums.TipoOrigenFlujo;

import java.util.List;

public record FlujoRequest(
        @NotBlank(message = "Indique el código")
        @Pattern(regexp = "^[A-Z][A-Z0-9_-]{1,39}$", message = "El código solo admite mayúsculas, números y guion")
        String codigo,
        @NotBlank(message = "Indique el nombre")
        @Pattern(regexp = "^[\\p{L}0-9 ._-]{2,120}$", message = "El nombre solo admite letras y números")
        String nombre,
        @NotNull(message = "Seleccione el origen") TipoOrigenFlujo tipoOrigen,
        Integer idTipoPermiso,
        @Size(max = 200) String descripcion,
        Boolean activo,
        @Valid List<FlujoPasoRequest> pasos
) {}
