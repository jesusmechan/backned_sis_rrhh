package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import pe.andina.rrhh.domain.model.enums.EstadoPostulacion;

public record PostulacionRequest(
        @NotBlank @Size(max = 80) String nombres,
        @NotBlank @Size(max = 80) String apellidos,
        @NotBlank @Size(max = 20) String documento,
        @Size(max = 120) String correo,
        @Size(max = 20) String telefono,
        @Min(0) Integer puntaje,
        EstadoPostulacion estado,
        @Size(max = 400) String observacion
) {}
