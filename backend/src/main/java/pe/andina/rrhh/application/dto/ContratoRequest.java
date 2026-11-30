package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import pe.andina.rrhh.domain.model.enums.EstadoContrato;
import pe.andina.rrhh.domain.model.enums.ModalidadContrato;
import pe.andina.rrhh.domain.model.enums.RegimenPensionario;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratoRequest(
        Integer idEmpleado,
        @NotNull ModalidadContrato modalidad,
        @NotNull Integer idHorario,
        @NotNull LocalDate fechaInicio,
        LocalDate fechaFin,
        @DecimalMin(value = "0", message = "La remuneración no puede ser negativa")
        BigDecimal remuneracionBasica,
        RegimenPensionario regimenPensionario,
        @Size(max = 20) String afpNombre,
        @Size(max = 20) String regimenLaboral,
        Boolean tieneAsignacionFamiliar,
        EstadoContrato estado,
        @Size(max = 400, message = "Las observaciones no pueden superar 400 caracteres")
        String observaciones
) {}
