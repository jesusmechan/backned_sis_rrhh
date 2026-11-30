package pe.andina.rrhh.application.service;
import pe.andina.rrhh.application.port.out.CurrentUserPort;
import pe.andina.rrhh.application.port.in.AuditoriaUseCase;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import pe.andina.rrhh.application.port.in.NotificacionUseCase;
import pe.andina.rrhh.application.port.in.SolicitudUseCase;
import org.springframework.transaction.annotation.Transactional;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.SolicitudHoraExtra;
import pe.andina.rrhh.domain.model.SolicitudPasoAprobacion;
import pe.andina.rrhh.domain.model.SolicitudPermiso;
import pe.andina.rrhh.domain.model.Usuario;
import pe.andina.rrhh.domain.model.enums.EstadoPasoAprobacion;
import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;
import pe.andina.rrhh.application.dto.BandejaItem;
import pe.andina.rrhh.application.dto.DecisionRequest;
import pe.andina.rrhh.application.dto.HistorialResponse;
import pe.andina.rrhh.application.dto.HoraExtraRequest;
import pe.andina.rrhh.application.dto.HoraExtraResponse;
import pe.andina.rrhh.application.dto.PasoResponse;
import pe.andina.rrhh.application.dto.PermisoRequest;
import pe.andina.rrhh.application.dto.PermisoResponse;
import pe.andina.rrhh.application.port.out.ConfiguracionAprobacionDetallePort;
import pe.andina.rrhh.application.port.out.ConfiguracionAprobacionPort;
import pe.andina.rrhh.application.port.out.HistorialSolicitudPort;
import pe.andina.rrhh.application.port.out.MetricsPort;
import pe.andina.rrhh.application.port.out.ParametroPort;
import pe.andina.rrhh.application.port.out.SolicitudAdjuntoPort;
import pe.andina.rrhh.application.port.out.SolicitudHoraExtraPort;
import pe.andina.rrhh.application.port.out.SolicitudPasoAprobacionPort;
import pe.andina.rrhh.application.port.out.SolicitudPermisoPort;
import pe.andina.rrhh.application.port.out.TipoPermisoPort;
import pe.andina.rrhh.domain.model.ConfiguracionAprobacion;
import pe.andina.rrhh.domain.model.TipoPermiso;
import pe.andina.rrhh.domain.model.enums.TipoOrigenFlujo;
import pe.andina.rrhh.domain.service.BandejaAsignacion;
import pe.andina.rrhh.domain.service.HoraExtraReglas;
import pe.andina.rrhh.domain.service.PermisoReglas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SolicitudService implements SolicitudUseCase {

    private final SolicitudPermisoPort permisoRepository;
    private final SolicitudHoraExtraPort horaExtraRepository;
    private final SolicitudPasoAprobacionPort pasoRepository;
    private final SolicitudAdjuntoPort adjuntoRepository;
    private final HistorialSolicitudPort historialRepository;
    private final TipoPermisoPort tipoPermisoRepository;
    private final ConfiguracionAprobacionPort flujoRepository;
    private final ConfiguracionAprobacionDetallePort detalleRepository;
    private final EmpleadoScope empleadoScope;
    private final PermisoReglas permisoReglas;
    private final HoraExtraReglas horaExtraReglas;
    private final EntityManager entityManager;
    private final AuditoriaUseCase auditoriaService;
    private final NotificacionUseCase notificacionService;

    private final CurrentUserPort currentUser;
    private final ParametroPort parametros;
    private final MetricsPort metrics;

    public SolicitudService(SolicitudPermisoPort permisoRepository,
                            SolicitudHoraExtraPort horaExtraRepository,
                            SolicitudPasoAprobacionPort pasoRepository,
                            SolicitudAdjuntoPort adjuntoRepository,
                            HistorialSolicitudPort historialRepository,
                            TipoPermisoPort tipoPermisoRepository,
                            ConfiguracionAprobacionPort flujoRepository,
                            ConfiguracionAprobacionDetallePort detalleRepository,
                            EmpleadoScope empleadoScope,
                            PermisoReglas permisoReglas,
                            HoraExtraReglas horaExtraReglas,
                            EntityManager entityManager,
                            AuditoriaUseCase auditoriaService,
                            NotificacionUseCase notificacionService,
                            CurrentUserPort currentUser,
                            ParametroPort parametros,
                            MetricsPort metrics) {
        this.parametros = parametros;
        this.permisoRepository = permisoRepository;
        this.horaExtraRepository = horaExtraRepository;
        this.pasoRepository = pasoRepository;
        this.adjuntoRepository = adjuntoRepository;
        this.historialRepository = historialRepository;
        this.tipoPermisoRepository = tipoPermisoRepository;
        this.flujoRepository = flujoRepository;
        this.detalleRepository = detalleRepository;
        this.empleadoScope = empleadoScope;
        this.permisoReglas = permisoReglas;
        this.horaExtraReglas = horaExtraReglas;
        this.entityManager = entityManager;
        this.auditoriaService = auditoriaService;
        this.notificacionService = notificacionService;
        this.currentUser = currentUser;
        this.metrics = metrics;
    }

    @Transactional
    public PermisoResponse crearPermiso(PermisoRequest request) {
        Empleado empleado = empleadoScope.resolverSolicitante(request.idEmpleado());
        var tipo = tipoPermisoRepository.findById(request.idTipoPermiso())
                .orElseThrow(() -> DomainException.badRequest("Tipo de permiso no existe"));
        permisoReglas.validarAlCrear(empleado, tipo, request);
        validarFlujoConSustento(tipo);
        SolicitudPermiso s = new SolicitudPermiso();
        s.setEmpleado(empleado);
        s.setTipoPermiso(tipo);
        s.setFechaInicio(request.fechaInicio());
        s.setFechaFin(request.fechaFin());
        s.setHoraInicio(request.horaInicio());
        s.setHoraFin(request.horaFin());
        s.setMotivo(request.motivo());
        s.setEstado(EstadoSolicitud.PENDIENTE);
        permisoRepository.saveAndFlush(s);
        entityManager.refresh(s);
        auditoriaService.registrar(currentUser.usuario(), "REGISTRAR", "PERMISO", s.getIdSolicitudPermiso(), s.getMotivo());
        metrics.solicitudCreada("PERMISO");
        notificarPasoEnCurso(pasoRepository.findBySolicitudPermiso_IdSolicitudPermisoOrderByNumeroPasoAsc(s.getIdSolicitudPermiso()));
        return toPermiso(s);
    }

    @Transactional
    public HoraExtraResponse crearHoraExtra(HoraExtraRequest request) {
        Empleado empleado = empleadoScope.resolverSolicitante(request.idEmpleado());
        horaExtraReglas.validarAlCrear(empleado, request);
        SolicitudHoraExtra s = new SolicitudHoraExtra();
        s.setEmpleado(empleado);
        s.setFecha(request.fecha());
        s.setHoraInicio(request.horaInicio());
        s.setHoraFin(request.horaFin());
        s.setCantidadHoras(request.cantidadHoras());
        s.setMotivo(request.motivo());
        s.setEstado(EstadoSolicitud.PENDIENTE);
        horaExtraRepository.saveAndFlush(s);
        entityManager.refresh(s);
        auditoriaService.registrar(currentUser.usuario(), "REGISTRAR", "HORA_EXTRA", s.getIdSolicitudHoraExtra(), s.getMotivo());
        metrics.solicitudCreada("HORA_EXTRA");
        notificarPasoEnCurso(pasoRepository.findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByNumeroPasoAsc(s.getIdSolicitudHoraExtra()));
        return toHoraExtra(s);
    }

    @Transactional(readOnly = true)
    public List<PermisoResponse> listarPermisos() {
        // Pantalla Permisos: solo las del usuario logueado. Aprobaciones → Bandeja; consolidado → Reportes.
        Integer idEmpleado = currentUser.idEmpleado();
        if (idEmpleado == null) {
            return List.of();
        }
        return permisoRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(idEmpleado)
                .stream().map(this::toPermiso).toList();
    }

    @Transactional(readOnly = true)
    public List<PermisoResponse> listarPermisosReporte() {
        return permisoRepository.findAll().stream().map(this::toPermiso).toList();
    }

    @Transactional(readOnly = true)
    public PermisoResponse obtenerPermiso(Integer id) {
        SolicitudPermiso s = permisoRepository.findById(id).orElseThrow(() -> DomainException.notFound("Solicitud no encontrada"));
        empleadoScope.assertPuedeConsultar(
                s.getEmpleado().getIdEmpleado(),
                participoEnCircuito(pasoRepository.findBySolicitudPermiso_IdSolicitudPermisoOrderByNumeroPasoAsc(s.getIdSolicitudPermiso())));
        return toPermiso(s);
    }

    @Transactional(readOnly = true)
    public List<HoraExtraResponse> listarHorasExtras() {
        Integer idEmpleado = currentUser.idEmpleado();
        if (idEmpleado == null) {
            return List.of();
        }
        return horaExtraRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(idEmpleado)
                .stream().map(this::toHoraExtra).toList();
    }

    @Transactional(readOnly = true)
    public List<HoraExtraResponse> listarHorasExtrasReporte() {
        return horaExtraRepository.findAll().stream().map(this::toHoraExtra).toList();
    }

    @Transactional(readOnly = true)
    public HoraExtraResponse obtenerHoraExtra(Integer id) {
        SolicitudHoraExtra s = horaExtraRepository.findById(id).orElseThrow(() -> DomainException.notFound("Solicitud no encontrada"));
        empleadoScope.assertPuedeConsultar(
                s.getEmpleado().getIdEmpleado(),
                participoEnCircuito(pasoRepository.findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByNumeroPasoAsc(s.getIdSolicitudHoraExtra())));
        return toHoraExtra(s);
    }

    @Transactional
    public PermisoResponse cancelarPermiso(Integer id) {
        SolicitudPermiso s = permisoRepository.findById(id).orElseThrow(() -> DomainException.notFound("Solicitud no encontrada"));
        empleadoScope.assertDuenio(s.getEmpleado().getIdEmpleado());
        exigirPendiente(s.getEstado());
        s.setEstado(EstadoSolicitud.CANCELADO);
        return toPermiso(s);
    }

    @Transactional
    public HoraExtraResponse cancelarHoraExtra(Integer id) {
        SolicitudHoraExtra s = horaExtraRepository.findById(id).orElseThrow(() -> DomainException.notFound("Solicitud no encontrada"));
        empleadoScope.assertDuenio(s.getEmpleado().getIdEmpleado());
        exigirPendiente(s.getEstado());
        s.setEstado(EstadoSolicitud.CANCELADO);
        return toHoraExtra(s);
    }

    @Transactional(readOnly = true)
    public BandejaItem pasoPendiente(Integer idPaso) {
        SolicitudPasoAprobacion paso = exigirPasoEnCurso(idPaso);
        if (!BandejaAsignacion.corresponde(paso, currentUser.idUsuario(), currentUser.codigoRol())) {
            throw DomainException.forbidden("Este paso no le corresponde");
        }
        return toBandeja(paso, true);
    }

    @Transactional
    public PasoResponse decidir(Integer idPaso, boolean aprobar, DecisionRequest request) {
        SolicitudPasoAprobacion paso = exigirPasoEnCurso(idPaso);
        if (!BandejaAsignacion.corresponde(paso, currentUser.idUsuario(), currentUser.codigoRol())) {
            throw DomainException.forbidden("Este paso no le corresponde");
        }
        var tipoActividad = paso.getTipoActividad();
        boolean esDecision = tipoActividad == null
                || tipoActividad == pe.andina.rrhh.domain.model.enums.TipoActividad.DECISION;
        boolean devolver = !aprobar
                && esDecision
                && paso.getAccionNoConforme() == pe.andina.rrhh.domain.model.enums.AccionNoConforme.DEVOLVER;
        if (!aprobar && !esDecision) {
            throw DomainException.badRequest("Esta actividad no admite rechazo; solo se puede completar");
        }
        int minRechazo = parametros.entero("comentario_rechazo_min_caracteres");
        if (!aprobar && request.comentario().trim().length() < minRechazo) {
            throw DomainException.badRequest(
                    (devolver ? "Al devolver" : "Al rechazar")
                            + ", el comentario debe tener al menos " + minRechazo + " caracteres");
        }
        if (aprobar && Boolean.TRUE.equals(paso.getRequiereAdjunto())) {
            exigirAdjuntosDelPaso(paso);
        }
        Usuario decisor = currentUser.usuario();
        paso.setUsuarioDecision(decisor);
        paso.setComentario(request.comentario());
        paso.setEstado(aprobar ? EstadoPasoAprobacion.APROBADO : EstadoPasoAprobacion.RECHAZADO);
        pasoRepository.saveAndFlush(paso);
        entityManager.flush();
        entityManager.refresh(paso);
        if (paso.getSolicitudPermiso() != null) {
            entityManager.refresh(paso.getSolicitudPermiso());
        }
        if (paso.getSolicitudHoraExtra() != null) {
            entityManager.refresh(paso.getSolicitudHoraExtra());
        }
        List<SolicitudPasoAprobacion> pasos = pasosDe(paso);
        pasos.forEach(entityManager::refresh);
        String accionAudit = aprobar
                ? (esDecision ? "APROBAR" : "COMPLETAR")
                : (devolver ? "DEVOLVER" : "RECHAZAR");
        auditoriaService.registrar(decisor, accionAudit, "PASO_APROBACION", idPaso, request.comentario());
        String origen = paso.getSolicitudPermiso() != null ? "PERMISO" : "HORA_EXTRA";
        metrics.aprobacionDecision(accionAudit, origen);
        notificarTrasDecision(pasos, paso, aprobar || devolver);
        return DtoMapper.paso(paso);
    }

    @Transactional(readOnly = true)
    public List<BandejaItem> bandeja(String vista) {
        if (vista != null && "SEGUIMIENTO".equalsIgnoreCase(vista.trim())) {
            return bandejaSeguimiento();
        }
        return bandejaPendientes();
    }

    @Transactional(readOnly = true)
    public List<HistorialResponse> historialPermiso(Integer id) {
        obtenerPermiso(id);
        return historialRepository.findBySolicitudPermiso_IdSolicitudPermisoOrderByIdHistorialAsc(id)
                .stream().map(DtoMapper::historial).toList();
    }

    @Transactional(readOnly = true)
    public List<HistorialResponse> historialHoraExtra(Integer id) {
        obtenerHoraExtra(id);
        return historialRepository.findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByIdHistorialAsc(id)
                .stream().map(DtoMapper::historial).toList();
    }

    private List<BandejaItem> bandejaPendientes() {
        return pasoRepository.findByEstado(EstadoPasoAprobacion.EN_CURSO).stream()
                .filter(p -> BandejaAsignacion.corresponde(p, currentUser.idUsuario(), currentUser.codigoRol()))
                .map(p -> toBandeja(p, true))
                .toList();
    }

    private List<BandejaItem> bandejaSeguimiento() {
        Map<String, BandejaItem> items = new LinkedHashMap<>();
        Integer idEmpleado = currentUser.idEmpleado();
        Integer idUsuario = currentUser.idUsuario();

        if (idEmpleado != null) {
            permisoRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(idEmpleado)
                    .forEach(s -> putSeguimiento(items, s));
            horaExtraRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(idEmpleado)
                    .forEach(s -> putSeguimiento(items, s));
        }

        Set<EstadoPasoAprobacion> resueltos = Set.of(
                EstadoPasoAprobacion.APROBADO,
                EstadoPasoAprobacion.RECHAZADO,
                EstadoPasoAprobacion.OMITIDO,
                EstadoPasoAprobacion.CANCELADO);

        List<SolicitudPasoAprobacion> participados = new ArrayList<>();
        participados.addAll(pasoRepository.findByUsuarioDecision_IdUsuario(idUsuario));
        participados.addAll(pasoRepository.findByUsuarioAsignado_IdUsuarioAndEstadoIn(idUsuario, resueltos));
        for (SolicitudPasoAprobacion paso : participados) {
            if (paso.getSolicitudPermiso() != null) {
                putSeguimiento(items, paso.getSolicitudPermiso());
            } else if (paso.getSolicitudHoraExtra() != null) {
                putSeguimiento(items, paso.getSolicitudHoraExtra());
            }
        }

        List<BandejaItem> data = new ArrayList<>(items.values());
        data.sort(Comparator.comparing(BandejaItem::fechaInicio, Comparator.nullsLast(Comparator.reverseOrder())));
        return data;
    }

    private void putSeguimiento(Map<String, BandejaItem> items, SolicitudPermiso s) {
        items.putIfAbsent("PERMISO-" + s.getIdSolicitudPermiso(), toBandejaSeguimiento(s));
    }

    private void putSeguimiento(Map<String, BandejaItem> items, SolicitudHoraExtra s) {
        items.putIfAbsent("HORA_EXTRA-" + s.getIdSolicitudHoraExtra(), toBandejaSeguimiento(s));
    }

    private BandejaItem toBandeja(SolicitudPasoAprobacion p, boolean puedeDecidir) {
        if (p.getSolicitudPermiso() != null) {
            SolicitudPermiso s = p.getSolicitudPermiso();
            return new BandejaItem(p.getIdPasoSolicitud(), "PERMISO", s.getIdSolicitudPermiso(),
                    s.getEmpleado().nombreCompleto(), s.getTipoPermiso().getNombre(),
                    p.getNumeroPaso(), p.getNombrePaso(), p.getTipoAprobador(), s.getMotivo(),
                    p.getFechaInicio() != null ? p.getFechaInicio() : s.getFechaCreacion(),
                    s.getEstado().name(), puedeDecidir);
        }
        SolicitudHoraExtra s = p.getSolicitudHoraExtra();
        return new BandejaItem(p.getIdPasoSolicitud(), "HORA_EXTRA", s.getIdSolicitudHoraExtra(),
                s.getEmpleado().nombreCompleto(), "Horas extras",
                p.getNumeroPaso(), p.getNombrePaso(), p.getTipoAprobador(), s.getMotivo(),
                p.getFechaInicio() != null ? p.getFechaInicio() : s.getFechaCreacion(),
                s.getEstado().name(), puedeDecidir);
    }

    private BandejaItem toBandejaSeguimiento(SolicitudPermiso s) {
        List<SolicitudPasoAprobacion> pasos = pasoRepository
                .findBySolicitudPermiso_IdSolicitudPermisoOrderByNumeroPasoAsc(s.getIdSolicitudPermiso());
        return toBandeja(pasoVisible(pasos), false, s.getEmpleado().nombreCompleto(),
                s.getTipoPermiso().getNombre(), s.getMotivo(), s.getFechaCreacion(),
                s.getEstado().name(), "PERMISO", s.getIdSolicitudPermiso());
    }

    private BandejaItem toBandejaSeguimiento(SolicitudHoraExtra s) {
        List<SolicitudPasoAprobacion> pasos = pasoRepository
                .findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByNumeroPasoAsc(s.getIdSolicitudHoraExtra());
        return toBandeja(pasoVisible(pasos), false, s.getEmpleado().nombreCompleto(),
                "Horas extras", s.getMotivo(), s.getFechaCreacion(),
                s.getEstado().name(), "HORA_EXTRA", s.getIdSolicitudHoraExtra());
    }

    private BandejaItem toBandeja(SolicitudPasoAprobacion p, boolean puedeDecidir, String solicitante,
                                 String tipoTramite, String motivo, java.time.OffsetDateTime fecha,
                                 String estadoSolicitud, String tipoSolicitud, Integer idSolicitud) {
        if (p == null) {
            return new BandejaItem(null, tipoSolicitud, idSolicitud, solicitante, tipoTramite,
                    null, null, null, motivo, fecha, estadoSolicitud, puedeDecidir);
        }
        return new BandejaItem(p.getIdPasoSolicitud(), tipoSolicitud, idSolicitud, solicitante, tipoTramite,
                p.getNumeroPaso(), p.getNombrePaso(), p.getTipoAprobador(), motivo,
                fecha != null ? fecha : p.getFechaInicio(), estadoSolicitud, puedeDecidir);
    }

    private SolicitudPasoAprobacion pasoVisible(List<SolicitudPasoAprobacion> pasos) {
        if (pasos == null || pasos.isEmpty()) {
            return null;
        }
        return pasos.stream()
                .filter(p -> p.getEstado() == EstadoPasoAprobacion.EN_CURSO)
                .findFirst()
                .orElse(pasos.get(pasos.size() - 1));
    }

    private SolicitudPasoAprobacion exigirPasoEnCurso(Integer idPaso) {
        SolicitudPasoAprobacion paso = pasoRepository.findById(idPaso)
                .orElseThrow(() -> DomainException.notFound("Paso no encontrado"));
        if (paso.getEstado() != EstadoPasoAprobacion.EN_CURSO) {
            throw DomainException.badRequest("Este paso ya no estÃ¡ pendiente de decisiÃ³n");
        }
        return paso;
    }

    private void exigirPendiente(EstadoSolicitud estado) {
        if (estado != EstadoSolicitud.PENDIENTE) {
            throw DomainException.badRequest("Solo se puede cancelar una solicitud pendiente");
        }
    }

    private void notificarPasoEnCurso(List<SolicitudPasoAprobacion> pasos) {
        pasos.stream()
                .filter(p -> p.getEstado() == EstadoPasoAprobacion.EN_CURSO)
                .findFirst()
                .ifPresent(p -> notificacionService.avisarPasoEnCurso(p, currentUser.idUsuario()));
    }

    private void notificarTrasDecision(List<SolicitudPasoAprobacion> pasos, SolicitudPasoAprobacion decidido, boolean aprobar) {
        Integer actor = currentUser.idUsuario();
        var siguiente = pasos.stream()
                .filter(p -> p.getEstado() == EstadoPasoAprobacion.EN_CURSO)
                .findFirst();
        if (siguiente.isPresent()) {
            notificacionService.avisarPasoEnCurso(siguiente.get(), actor);
            return;
        }
        notificacionService.avisarResultado(decidido, aprobar, actor);
    }

    private List<SolicitudPasoAprobacion> pasosDe(SolicitudPasoAprobacion paso) {
        if (paso.getSolicitudPermiso() != null) {
            return pasoRepository.findBySolicitudPermiso_IdSolicitudPermisoOrderByNumeroPasoAsc(
                    paso.getSolicitudPermiso().getIdSolicitudPermiso());
        }
        return pasoRepository.findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByNumeroPasoAsc(
                paso.getSolicitudHoraExtra().getIdSolicitudHoraExtra());
    }

    private void validarFlujoConSustento(TipoPermiso tipo) {
        if (!Boolean.TRUE.equals(tipo.getRequiereSustento())) {
            return;
        }
        ConfiguracionAprobacion cfg = flujoRepository
                .findFirstByTipoOrigenAndTipoPermiso_IdTipoPermisoAndActivoTrue(
                        TipoOrigenFlujo.PERMISO, tipo.getIdTipoPermiso())
                .or(() -> flujoRepository.findFirstByTipoOrigenAndTipoPermisoIsNullAndActivoTrue(TipoOrigenFlujo.PERMISO))
                .orElseThrow(() -> DomainException.badRequest(
                        "No hay un flujo activo para el tipo de permiso " + tipo.getNombre()));
        boolean tienePasoConAdjunto = detalleRepository
                .findByConfiguracion_IdConfiguracionOrderByNumeroPasoAsc(cfg.getIdConfiguracion())
                .stream()
                .anyMatch(d -> Boolean.TRUE.equals(d.getActivo()) && Boolean.TRUE.equals(d.getRequiereAdjunto()));
        if (!tienePasoConAdjunto) {
            throw DomainException.badRequest(
                    "El tipo \"" + tipo.getNombre() + "\" exige sustento: configure al menos un paso del flujo con requiereAdjunto");
        }
    }

    private void exigirAdjuntosDelPaso(SolicitudPasoAprobacion paso) {
        if (paso.getSolicitudPermiso() == null) {
            throw DomainException.badRequest("Este paso exige adjunto, pero la solicitud no admite evidencia");
        }
        long cantidad = adjuntoRepository.countBySolicitudPermiso_IdSolicitudPermiso(
                paso.getSolicitudPermiso().getIdSolicitudPermiso());
        if (cantidad <= 0) {
            throw DomainException.badRequest(
                    "Debe adjuntar el sustento antes de completar el paso \"" + paso.getNombrePaso() + "\"");
        }
    }

    private PermisoResponse toPermiso(SolicitudPermiso s) {
        int adjuntos = (int) adjuntoRepository.countBySolicitudPermiso_IdSolicitudPermiso(s.getIdSolicitudPermiso());
        int umbralCitt = parametros.entero("descanso_medico_dias_canje_citt");
        return DtoMapper.permiso(s,
                pasoRepository.findBySolicitudPermiso_IdSolicitudPermisoOrderByNumeroPasoAsc(s.getIdSolicitudPermiso()),
                adjuntos, umbralCitt);
    }

    private HoraExtraResponse toHoraExtra(SolicitudHoraExtra s) {
        return DtoMapper.horaExtra(s, pasoRepository.findBySolicitudHoraExtra_IdSolicitudHoraExtraOrderByNumeroPasoAsc(s.getIdSolicitudHoraExtra()));
    }

    private boolean participoEnCircuito(List<SolicitudPasoAprobacion> pasos) {
        Integer idUsuario = currentUser.idUsuario();
        String codigoRol = currentUser.codigoRol();
        if (pasos == null || idUsuario == null) {
            return false;
        }
        return pasos.stream().anyMatch(p ->
                (p.getUsuarioDecision() != null && idUsuario.equals(p.getUsuarioDecision().getIdUsuario()))
                        || (p.getUsuarioAsignado() != null && idUsuario.equals(p.getUsuarioAsignado().getIdUsuario()))
                        || BandejaAsignacion.corresponde(p, idUsuario, codigoRol));
    }
}
