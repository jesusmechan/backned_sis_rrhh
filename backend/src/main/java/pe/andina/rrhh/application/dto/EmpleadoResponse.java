package pe.andina.rrhh.application.dto;

import pe.andina.rrhh.domain.model.enums.EstadoEmpleado;
import pe.andina.rrhh.domain.model.enums.SexoEmpleado;
import pe.andina.rrhh.domain.model.enums.TipoContrato;
import pe.andina.rrhh.domain.model.enums.TipoDocumento;

import java.time.LocalDate;
import java.time.LocalTime;

public record EmpleadoResponse(
        Integer idEmpleado,
        String codigoEmpleado,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String nombreCompleto,
        LocalDate fechaNacimiento,
        SexoEmpleado sexo,
        String correoInstitucional,
        String correoPersonal,
        String telefono,
        String direccion,
        LocalDate fechaIngreso,
        LocalDate fechaCese,
        Integer idArea,
        String area,
        Integer idCargo,
        String cargo,
        Integer idHorario,
        String horario,
        TipoContrato tipoContrato,
        EstadoEmpleado estado,
        Integer idJefeInmediato,
        String jefeInmediato,
        LocalTime horaIngreso,
        LocalTime horaSalida
) {}
