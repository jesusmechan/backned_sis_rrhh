package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoContrato;
import pe.andina.rrhh.domain.model.enums.ModalidadContrato;
import pe.andina.rrhh.domain.model.enums.RegimenPensionario;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratoResponse(
        Integer idContrato,
        String codigo,
        Integer idEmpleado,
        String empleado,
        String codigoEmpleado,
        ModalidadContrato modalidad,
        Integer idHorario,
        String horario,
        String horaIngreso,
        String horaSalida,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        BigDecimal remuneracionBasica,
        RegimenPensionario regimenPensionario,
        String afpNombre,
        String afp,
        String regimenLaboral,
        String regimenLaboralNombre,
        boolean tieneAsignacionFamiliar,
        EstadoContrato estado,
        String observaciones,
        VacacionSaldoResponse vacaciones
) {}
