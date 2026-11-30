package pe.andina.rrhh.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import pe.andina.rrhh.domain.model.enums.EstadoEmpleado;
import pe.andina.rrhh.domain.model.enums.SexoEmpleado;
import pe.andina.rrhh.domain.model.enums.TipoContrato;
import pe.andina.rrhh.domain.model.enums.TipoDocumento;

import java.time.LocalDate;

public record EmpleadoRequest(
        @NotBlank(message = "Indique el código")
        @Size(max = 20)
        String codigoEmpleado,
        TipoDocumento tipoDocumento,
        @NotBlank(message = "Indique el documento")
        @Size(max = 20)
        @Pattern(regexp = "^[A-Z0-9]+$", message = "El documento solo admite letras y números")
        String numeroDocumento,
        @NotBlank(message = "Indique los nombres")
        @Pattern(regexp = "^\\p{L}+(?:[ '\\-]\\p{L}+)*$", message = "Los nombres solo admiten letras")
        String nombres,
        @NotBlank(message = "Indique el apellido paterno")
        @Pattern(regexp = "^\\p{L}+(?:[ '\\-]\\p{L}+)*$", message = "El apellido paterno solo admite letras")
        String apellidoPaterno,
        @Pattern(regexp = "^$|^\\p{L}+(?:[ '\\-]\\p{L}+)*$", message = "El apellido materno solo admite letras")
        String apellidoMaterno,
        LocalDate fechaNacimiento,
        SexoEmpleado sexo,
        @NotBlank(message = "Indique el correo institucional")
        @Email(message = "Indique un correo institucional válido")
        @Size(max = 120)
        String correoInstitucional,
        @Email(message = "Indique un correo personal válido")
        @Size(max = 120)
        String correoPersonal,
        @Pattern(regexp = "^$|^\\d{7,9}$", message = "El teléfono debe tener entre 7 y 9 dígitos")
        String telefono,
        @Size(max = 200)
        @Pattern(regexp = "^[\\p{L}0-9\\s.,#\\-/°]*$", message = "La dirección contiene caracteres no permitidos")
        String direccion,
        @NotNull LocalDate fechaIngreso,
        LocalDate fechaCese,
        @NotNull Integer idArea,
        @NotNull Integer idCargo,
        @NotNull Integer idHorario,
        TipoContrato tipoContrato,
        EstadoEmpleado estado,
        Integer idJefeInmediato
) {}
