package pe.andina.rrhh.application.service;

import pe.andina.rrhh.domain.model.Auditoria;
import pe.andina.rrhh.domain.model.ConfiguracionAprobacion;
import pe.andina.rrhh.domain.model.ConfiguracionAprobacionDetalle;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.HistorialSolicitud;
import pe.andina.rrhh.domain.model.Marcacion;
import pe.andina.rrhh.domain.model.SolicitudHoraExtra;
import pe.andina.rrhh.domain.model.SolicitudPasoAprobacion;
import pe.andina.rrhh.domain.model.SolicitudPermiso;
import pe.andina.rrhh.domain.model.Usuario;
import pe.andina.rrhh.application.dto.AuditoriaResponse;
import pe.andina.rrhh.application.dto.EmpleadoResponse;
import pe.andina.rrhh.application.dto.FlujoPasoRequest;
import pe.andina.rrhh.application.dto.FlujoResponse;
import pe.andina.rrhh.application.dto.HistorialResponse;
import pe.andina.rrhh.application.dto.HoraExtraResponse;
import pe.andina.rrhh.application.dto.MarcacionResponse;
import pe.andina.rrhh.application.dto.PasoResponse;
import pe.andina.rrhh.application.dto.PermisoResponse;
import pe.andina.rrhh.application.dto.UsuarioResponse;

import java.util.List;

public final class DtoMapper {
    private DtoMapper() {}

    public static EmpleadoResponse empleado(Empleado e) {
        return new EmpleadoResponse(
                e.getIdEmpleado(), e.getCodigoEmpleado(), e.getTipoDocumento(), e.getNumeroDocumento(),
                e.getNombres(), e.getApellidoPaterno(), e.getApellidoMaterno(), e.nombreCompleto(),
                e.getFechaNacimiento(), e.getSexo(), e.getCorreoInstitucional(), e.getCorreoPersonal(),
                e.getTelefono(), e.getDireccion(), e.getFechaIngreso(), e.getFechaCese(),
                e.getArea().getIdArea(), e.getArea().getNombre(),
                e.getCargo().getIdCargo(), e.getCargo().getNombre(),
                e.getHorario().getIdHorario(), e.getHorario().getNombre(),
                e.getTipoContrato(), e.getEstado(),
                e.getJefeInmediato() != null ? e.getJefeInmediato().getIdEmpleado() : null,
                e.getJefeInmediato() != null ? e.getJefeInmediato().nombreCompleto() : null,
                e.getHorario().getHoraIngreso(), e.getHorario().getHoraSalida()
        );
    }

    public static UsuarioResponse usuario(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(), u.getNombreUsuario(), u.getCorreo(), u.getActivo(), u.getUltimoAcceso(),
                u.getRol().getIdRol(), u.getRol().getCodigo(), u.getRol().getNombre(),
                u.getEmpleado() != null ? u.getEmpleado().getIdEmpleado() : null,
                u.getEmpleado() != null ? u.getEmpleado().nombreCompleto() : null
        );
    }

    public static PasoResponse paso(SolicitudPasoAprobacion p) {
        return new PasoResponse(
                p.getIdPasoSolicitud(), p.getNumeroPaso(), p.getNombrePaso(), p.getTipoAprobador(),
                p.getRol() != null ? p.getRol().getNombre() : null,
                p.getUsuarioAsignado() != null ? p.getUsuarioAsignado().getNombreUsuario() : null,
                Boolean.TRUE.equals(p.getRequiereAdjunto()),
                p.getTipoActividad(),
                p.getAccionNoConforme(),
                p.getNumeroPasoDevolver(),
                p.getEstado(),
                p.getUsuarioDecision() != null ? p.getUsuarioDecision().getNombreUsuario() : null,
                p.getFechaInicio(), p.getFechaDecision(), p.getComentario()
        );
    }

    public static PermisoResponse permiso(SolicitudPermiso s, List<SolicitudPasoAprobacion> pasos,
                                          int cantidadAdjuntos, int diasUmbralCanjeCitt) {
        long dias = s.getFechaFin().toEpochDay() - s.getFechaInicio().toEpochDay() + 1;
        boolean esDescansoMedico = s.getTipoPermiso() != null
                && "SALUD".equalsIgnoreCase(s.getTipoPermiso().getCodigo());
        boolean requiereCanjeCitt = esDescansoMedico && dias > diasUmbralCanjeCitt;
        return new PermisoResponse(
                s.getIdSolicitudPermiso(),
                s.getEmpleado().getIdEmpleado(), s.getEmpleado().nombreCompleto(),
                s.getTipoPermiso().getIdTipoPermiso(), s.getTipoPermiso().getNombre(),
                s.getTipoPermiso().getCodigo(),
                Boolean.TRUE.equals(s.getTipoPermiso().getRequiereSustento()),
                Boolean.TRUE.equals(s.getTipoPermiso().getJustificaAsistencia()),
                requiereCanjeCitt,
                s.getConfiguracion() != null ? s.getConfiguracion().getNombre() : null,
                s.getFechaInicio(), s.getFechaFin(), s.getHoraInicio(), s.getHoraFin(),
                s.getMotivo(), s.getEstado(), s.getFechaCreacion(),
                cantidadAdjuntos,
                pasos.stream().map(DtoMapper::paso).toList()
        );
    }

    public static HoraExtraResponse horaExtra(SolicitudHoraExtra s, List<SolicitudPasoAprobacion> pasos) {
        return new HoraExtraResponse(
                s.getIdSolicitudHoraExtra(),
                s.getEmpleado().getIdEmpleado(), s.getEmpleado().nombreCompleto(),
                s.getConfiguracion() != null ? s.getConfiguracion().getNombre() : null,
                s.getFecha(), s.getHoraInicio(), s.getHoraFin(), s.getCantidadHoras(),
                s.getMotivo(), s.getEstado(), s.getFechaCreacion(),
                pasos.stream().map(DtoMapper::paso).toList()
        );
    }

    public static MarcacionResponse marcacion(Marcacion m) {
        return new MarcacionResponse(
                m.getIdMarcacion(), m.getEmpleado().getIdEmpleado(), m.getEmpleado().nombreCompleto(),
                m.getTipo(), m.getFechaHora(), m.getFecha(), m.getOrigen(), m.getObservacion()
        );
    }

    public static FlujoResponse flujo(ConfiguracionAprobacion c, List<ConfiguracionAprobacionDetalle> pasos) {
        return new FlujoResponse(
                c.getIdConfiguracion(), c.getCodigo(), c.getNombre(), c.getTipoOrigen(),
                c.getTipoPermiso() != null ? c.getTipoPermiso().getIdTipoPermiso() : null,
                c.getTipoPermiso() != null ? c.getTipoPermiso().getNombre() : null,
                c.getDescripcion(), c.getActivo(),
                pasos.stream().map(p -> new FlujoPasoRequest(
                        p.getNumeroPaso(), p.getNombrePaso(), p.getTipoAprobador(),
                        p.getRol() != null ? p.getRol().getIdRol() : null,
                        p.getUsuario() != null ? p.getUsuario().getIdUsuario() : null,
                        p.getEsObligatorio(),
                        Boolean.TRUE.equals(p.getRequiereAdjunto()),
                        p.getTipoActividad(),
                        p.getAccionNoConforme(),
                        p.getNumeroPasoDevolver(),
                        p.getRol() != null ? p.getRol().getNombre() : null,
                        p.getUsuario() != null ? p.getUsuario().getNombreUsuario() : null
                )).toList()
        );
    }

    public static HistorialResponse historial(HistorialSolicitud h) {
        return new HistorialResponse(
                h.getIdHistorial(), h.getAccion().name(),
                h.getEstadoAnterior() != null ? h.getEstadoAnterior().name() : null,
                h.getEstadoNuevo().name(),
                h.getUsuario().getNombreUsuario(),
                h.getComentario(), h.getFechaHora()
        );
    }

    public static AuditoriaResponse auditoria(Auditoria a) {
        return new AuditoriaResponse(
                a.getIdAuditoria(),
                a.getUsuario() != null ? a.getUsuario().getNombreUsuario() : null,
                a.getAccion(), a.getEntidad(), a.getIdEntidad(), a.getDetalle(), a.getFechaHora()
        );
    }
}
