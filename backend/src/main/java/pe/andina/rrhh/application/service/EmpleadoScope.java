package pe.andina.rrhh.application.service;

import pe.andina.rrhh.application.port.in.EmpleadoUseCase;
import pe.andina.rrhh.application.port.out.CurrentUserPort;
import org.springframework.stereotype.Service;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.Empleado;

@Service
public class EmpleadoScope {

    private final EmpleadoUseCase empleadoService;
    private final CurrentUserPort currentUser;

    public EmpleadoScope(EmpleadoUseCase empleadoService,
                         CurrentUserPort currentUser) {
        this.empleadoService = empleadoService;
        this.currentUser = currentUser;
    }

    public Empleado resolverSolicitante(Integer idEmpleadoRequest) {
        if (currentUser.alcanceTotal() && idEmpleadoRequest != null) {
            return empleadoService.buscar(idEmpleadoRequest);
        }
        if (currentUser.idEmpleado() == null) {
            throw DomainException.badRequest("El usuario no está asociado a un trabajador");
        }
        return empleadoService.buscar(currentUser.idEmpleado());
    }

    /** Solo el dueño de la solicitud (p. ej. cancelar o subir adjunto). */
    public void assertDuenio(Integer idEmpleado) {
        if (currentUser.idEmpleado() == null || !idEmpleado.equals(currentUser.idEmpleado())) {
            throw DomainException.forbidden("Solo el solicitante puede realizar esta acción");
        }
    }

    /**
     * Consulta de detalle: dueño o quien participa en el circuito (bandeja / seguimiento).
     * No abre el listado de Permisos a RR. HH./jefes; eso va por bandeja o reportes.
     */
    public void assertPuedeConsultar(Integer idEmpleado, boolean participo) {
        if (idEmpleado.equals(currentUser.idEmpleado()) || participo) {
            return;
        }
        throw DomainException.forbidden("No puede consultar solicitudes de otro trabajador");
    }

    public void assertMismaPersona(Integer idEmpleado) {
        if (currentUser.alcanceTotal()) {
            return;
        }
        if (!idEmpleado.equals(currentUser.idEmpleado())) {
            throw DomainException.forbidden("No puede consultar la asistencia de otro trabajador");
        }
    }

    /** Alcance total u organización: cualquiera. Alcance de equipo: solo su equipo directo. */
    public void assertPuedeGestionarEquipo(Empleado subordinado) {
        if (currentUser.alcanceOrganizacion()) {
            return;
        }
        if (currentUser.alcanceEquipo() && esJefeDirectoDe(subordinado)) {
            return;
        }
        throw DomainException.forbidden("Solo puede gestionar a su equipo directo");
    }

    public boolean esJefeDirectoDe(Empleado subordinado) {
        Integer jefeId = currentUser.idEmpleado();
        return jefeId != null
                && subordinado.getJefeInmediato() != null
                && jefeId.equals(subordinado.getJefeInmediato().getIdEmpleado());
    }
}
