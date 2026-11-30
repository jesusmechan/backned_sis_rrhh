package pe.andina.rrhh.application.service;
import pe.andina.rrhh.application.port.out.CurrentUserPort;
import pe.andina.rrhh.application.port.in.AuditoriaUseCase;
import pe.andina.rrhh.application.port.out.ParametroPort;
import pe.andina.rrhh.application.port.out.BoletaPdfPort;

import org.springframework.stereotype.Service;
import pe.andina.rrhh.application.port.in.PlanillaUseCase;
import org.springframework.transaction.annotation.Transactional;
import pe.andina.rrhh.domain.exception.DomainException;
import pe.andina.rrhh.domain.model.AsientoContable;
import pe.andina.rrhh.domain.model.AsientoLinea;
import pe.andina.rrhh.domain.model.Contrato;
import pe.andina.rrhh.domain.model.CuentaContable;
import pe.andina.rrhh.domain.model.Empleado;
import pe.andina.rrhh.domain.model.Planilla;
import pe.andina.rrhh.domain.model.PlanillaDetalle;
import pe.andina.rrhh.domain.model.SolicitudHoraExtra;
import pe.andina.rrhh.domain.model.SolicitudPermiso;
import pe.andina.rrhh.domain.model.enums.EstadoAsiento;
import pe.andina.rrhh.domain.model.enums.EstadoContrato;
import pe.andina.rrhh.domain.model.enums.EstadoEmpleado;
import pe.andina.rrhh.domain.model.enums.EstadoPlanilla;
import pe.andina.rrhh.domain.model.enums.EstadoSolicitud;
import pe.andina.rrhh.domain.model.enums.ModalidadContrato;
import pe.andina.rrhh.domain.model.RegimenLaboral;
import pe.andina.rrhh.domain.model.enums.RegimenPensionario;
import pe.andina.rrhh.application.port.out.ReglasPlanillaPort;
import pe.andina.rrhh.application.dto.AsientoLineaResponse;
import pe.andina.rrhh.application.dto.AsientoResponse;
import pe.andina.rrhh.application.dto.PlanillaDetalleResponse;
import pe.andina.rrhh.application.dto.PlanillaRequest;
import pe.andina.rrhh.application.dto.PlanillaResponse;
import pe.andina.rrhh.application.dto.BoletaPdfFile;
import pe.andina.rrhh.application.port.out.AsientoContablePort;
import pe.andina.rrhh.application.port.out.ContratoPort;
import pe.andina.rrhh.application.port.out.CuentaContablePort;
import pe.andina.rrhh.application.port.out.EmpleadoPort;
import pe.andina.rrhh.application.port.out.MetricsPort;
import pe.andina.rrhh.application.port.out.PlanillaDetallePort;
import pe.andina.rrhh.application.port.out.PlanillaPort;
import pe.andina.rrhh.application.port.out.SolicitudHoraExtraPort;
import pe.andina.rrhh.application.port.out.SolicitudPermisoPort;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
public class PlanillaService implements PlanillaUseCase {

    private static final BigDecimal CERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final PlanillaPort planillaRepository;
    private final PlanillaDetallePort detalleRepository;
    private final AsientoContablePort asientoRepository;
    private final EmpleadoPort empleadoRepository;
    private final ContratoPort contratoRepository;
    private final SolicitudHoraExtraPort horaExtraRepository;
    private final SolicitudPermisoPort permisoRepository;
    private final ParametroPort parametros;
    private final CuentaContablePort cuentaRepository;
    private final AuditoriaUseCase auditoriaService;
    private final BoletaPdfPort boletaPdfService;

    private final CurrentUserPort currentUser;
    private final ReglasPlanillaPort reglas;
    private final MetricsPort metrics;

    public PlanillaService(PlanillaPort planillaRepository,
                           PlanillaDetallePort detalleRepository,
                           AsientoContablePort asientoRepository,
                           EmpleadoPort empleadoRepository,
                           ContratoPort contratoRepository,
                           SolicitudHoraExtraPort horaExtraRepository,
                           SolicitudPermisoPort permisoRepository,
                           ParametroPort parametros,
                           CuentaContablePort cuentaRepository,
                           AuditoriaUseCase auditoriaService,
                           BoletaPdfPort boletaPdfService,
                           CurrentUserPort currentUser,
                           ReglasPlanillaPort reglas,
                           MetricsPort metrics) {
        this.reglas = reglas;
        this.planillaRepository = planillaRepository;
        this.detalleRepository = detalleRepository;
        this.asientoRepository = asientoRepository;
        this.empleadoRepository = empleadoRepository;
        this.contratoRepository = contratoRepository;
        this.horaExtraRepository = horaExtraRepository;
        this.permisoRepository = permisoRepository;
        this.parametros = parametros;
        this.cuentaRepository = cuentaRepository;
        this.auditoriaService = auditoriaService;
        this.boletaPdfService = boletaPdfService;
        this.currentUser = currentUser;
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public List<PlanillaResponse> listar() {
        return planillaRepository.findAllByOrderByAnioDescMesDesc().stream()
                .map(p -> toResponse(p, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanillaResponse obtener(Integer id) {
        Planilla p = buscar(id);
        return toResponse(p, detalleRepository.findByPlanilla_IdPlanillaOrderByIdDetalleAsc(id));
    }

    @Transactional
    public PlanillaResponse crear(PlanillaRequest request) {
        planillaRepository.findByAnioAndMes(request.anio(), request.mes()).ifPresent(p -> {
            throw DomainException.conflict("Ya existe una planilla para " + periodo(p.getAnio(), p.getMes()));
        });
        Planilla p = new Planilla();
        p.setAnio(request.anio());
        p.setMes(request.mes());
        p.setObservaciones(request.observaciones());
        p.setEstado(EstadoPlanilla.BORRADOR);
        planillaRepository.save(p);
        auditoriaService.registrar(currentUser.usuario(), "CREAR", "PLANILLA", p.getIdPlanilla(), periodo(p.getAnio(), p.getMes()));
        metrics.planillaAccion("crear");
        return toResponse(p, List.of());
    }

    @Transactional
    public PlanillaResponse calcular(Integer id) {
        long started = System.nanoTime();
        Planilla p = buscar(id);
        if (p.getEstado() == EstadoPlanilla.CERRADA) {
            throw DomainException.badRequest("La planilla cerrada no se vuelve a calcular");
        }
        if (p.getEstado() == EstadoPlanilla.ANULADA) {
            throw DomainException.badRequest("La planilla anulada no se puede calcular");
        }
        detalleRepository.deleteByPlanilla_IdPlanilla(id);
        detalleRepository.flush();
        YearMonth ym = YearMonth.of(p.getAnio(), p.getMes());
        LocalDate desde = ym.atDay(1);
        LocalDate hasta = ym.atEndOfMonth();
        PlanillaCalculoPeruDinamico calc = new PlanillaCalculoPeruDinamico(parametros, reglas);

        BigDecimal tBruto = CERO;
        BigDecimal tDesc = CERO;
        BigDecimal tAporte = CERO;
        BigDecimal tNeto = CERO;

        for (Empleado empleado : empleadoRepository.findAll()) {
            if (empleado.getEstado() != EstadoEmpleado.ACTIVO) {
                continue;
            }
            Contrato contrato = contratoRepository
                    .findFirstByEmpleado_IdEmpleadoAndEstado(empleado.getIdEmpleado(), EstadoContrato.VIGENTE)
                    .orElse(null);
            if (contrato == null || contrato.getFechaInicio().isAfter(hasta)) {
                continue;
            }
            if (contrato.getFechaFin() != null && contrato.getFechaFin().isBefore(desde)) {
                continue;
            }
            PlanillaDetalle d = calcularBoleta(p, empleado, contrato, desde, hasta, calc, ym);
            detalleRepository.save(d);
            tBruto = tBruto.add(d.getBruto());
            tDesc = tDesc.add(d.totalDescuentosTrabajador());
            tAporte = tAporte.add(d.getEssalud());
            tNeto = tNeto.add(d.getNeto());
        }
        p.setTotalBruto(tBruto);
        p.setTotalDescuentos(tDesc);
        p.setTotalAportes(tAporte);
        p.setTotalNeto(tNeto);
        p.setEstado(EstadoPlanilla.CALCULADA);
        p.setFechaCalculo(OffsetDateTime.now());
        auditoriaService.registrar(currentUser.usuario(), "CALCULAR", "PLANILLA", id, periodo(p.getAnio(), p.getMes()));
        metrics.planillaAccion("calcular");
        metrics.planillaCalculoDuration((System.nanoTime() - started) / 1_000_000L);
        return toResponse(p, detalleRepository.findByPlanilla_IdPlanillaOrderByIdDetalleAsc(id));
    }

    @Transactional
    public PlanillaResponse cerrar(Integer id) {
        Planilla p = buscar(id);
        if (p.getEstado() != EstadoPlanilla.CALCULADA) {
            throw DomainException.badRequest("Solo se cierra una planilla calculada");
        }
        if (asientoRepository.findByPlanilla_IdPlanilla(id).isPresent()) {
            throw DomainException.conflict("Esta planilla ya tiene asiento contable");
        }
        p.setEstado(EstadoPlanilla.CERRADA);
        p.setFechaCierre(OffsetDateTime.now());
        AsientoContable asiento = generarAsiento(p);
        asientoRepository.save(asiento);
        auditoriaService.registrar(currentUser.usuario(), "CERRAR", "PLANILLA", id, asiento.getCodigo());
        metrics.planillaAccion("cerrar");
        return toResponse(p, detalleRepository.findByPlanilla_IdPlanillaOrderByIdDetalleAsc(id));
    }

    @Transactional(readOnly = true)
    public BoletaPdfFile pdfBoletas(Integer id) {
        Planilla p = exigirExportable(id);
        List<PlanillaDetalle> boletas = detalleRepository.findCompletosByPlanilla(id);
        return new BoletaPdfFile(
                boletaPdfService.exportarPlanilla(p, boletas),
                String.format("boletas-%d-%02d.pdf", p.getAnio(), p.getMes()));
    }

    @Transactional(readOnly = true)
    public BoletaPdfFile pdfBoleta(Integer id, Integer idDetalle) {
        Planilla p = exigirExportable(id);
        PlanillaDetalle d = detalleRepository.findCompleto(id, idDetalle)
                .orElseThrow(() -> DomainException.notFound("Boleta no encontrada"));
        String codigo = d.getEmpleado() != null && d.getEmpleado().getCodigoEmpleado() != null
                ? d.getEmpleado().getCodigoEmpleado().replaceAll("[^A-Za-z0-9-]", "")
                : "boleta";
        return new BoletaPdfFile(
                boletaPdfService.exportarBoleta(p, d),
                String.format("boleta-%s-%d-%02d.pdf", codigo, p.getAnio(), p.getMes()));
    }

    private Planilla exigirExportable(Integer id) {
        Planilla p = buscar(id);
        if (p.getEstado() != EstadoPlanilla.CALCULADA && p.getEstado() != EstadoPlanilla.CERRADA) {
            throw DomainException.badRequest("Calcule la planilla antes de exportar las boletas");
        }
        return p;
    }

    @Transactional(readOnly = true)
    public List<AsientoResponse> listarAsientos() {
        return asientoRepository.findAllConLineas().stream().map(this::toAsiento).toList();
    }

    @Transactional(readOnly = true)
    public AsientoResponse obtenerAsiento(Integer id) {
        return toAsiento(asientoRepository.findConLineas(id).orElseThrow(() -> DomainException.notFound("Asiento no encontrado")));
    }

    private PlanillaDetalle calcularBoleta(Planilla p, Empleado empleado, Contrato contrato,
                                          LocalDate desde, LocalDate hasta, PlanillaCalculoPeruDinamico calc, YearMonth periodo) {
        RegimenLaboral regimenLaboral = reglas.regimen(contrato.getRegimenLaboral());

        BigDecimal sueldoContrato = contrato.getRemuneracionBasica() == null || contrato.getRemuneracionBasica().signum() <= 0
                ? (contrato.getModalidad() == ModalidadContrato.PRACTICANTE
                        ? parametros.decimal("subvencion_practicante_minima")
                        : calc.rmv(hasta))
                : contrato.getRemuneracionBasica();
        sueldoContrato = sueldoContrato.setScale(2, RoundingMode.HALF_UP);

        BigDecimal diasMes = calc.diasMes();
        BigDecimal diasComputados = diasComputadosEnMes(contrato, desde, hasta, diasMes);
        BigDecimal basica = calc.prorratear(sueldoContrato, diasComputados);
        boolean colaborador = contrato.getModalidad() != ModalidadContrato.PRACTICANTE;
        boolean asignacion = colaborador && contrato.isTieneAsignacionFamiliar();
        BigDecimal asigFamiliar = calc.prorratear(calc.asignacionFamiliarMensual(asignacion, hasta), diasComputados);

        // Valor hora y HE sobre remuneración ordinaria (básica + asignación familiar del mes)
        BigDecimal ordinaria = basica.add(asigFamiliar);
        BigDecimal horas = horasExtras(empleado.getIdEmpleado(), desde, hasta);
        BigDecimal montoHe = calc.montoHorasExtras(ordinaria, horas);

        BigDecimal diasAus = diasNoLaborados(empleado.getIdEmpleado(), desde, hasta);
        BigDecimal descAus = diasAus.multiply(sueldoContrato).divide(diasMes, 2, RoundingMode.HALF_UP);

        BigDecimal bruto = ordinaria.add(montoHe).setScale(2, RoundingMode.HALF_UP);
        // Base de aportes: bruto menos descuento por ausencias (días no pagados)
        BigDecimal baseAporte = bruto.subtract(descAus).max(CERO);

        RegimenPensionario regimenPension = resolverRegimen(contrato, colaborador);
        PlanillaCalculoPeruDinamico.Pension pension = calc.calcularPension(regimenPension, contrato.getAfpNombre(), baseAporte, periodo);
        BigDecimal quinta = colaborador ? calc.retencionQuintaMensual(baseAporte, p.getAnio()) : CERO;
        BigDecimal essalud = calc.essaludEmpleador(baseAporte, regimenLaboral, hasta, colaborador);
        BigDecimal neto = baseAporte
                .subtract(pension.total())
                .subtract(quinta)
                .max(CERO)
                .setScale(2, RoundingMode.HALF_UP);

        // Proyectar beneficios semestrales según régimen laboral
        BigDecimal mesesSemestre = diasComputados.multiply(calc.mesesSemestre()).divide(diasMes, 2, RoundingMode.HALF_UP);
        BigDecimal remuneracionComputable = ordinaria;
        BigDecimal gratificacionProyectada = calc.gratificacion(remuneracionComputable, regimenLaboral, mesesSemestre);
        BigDecimal ctsProyectado = calc.ctsSemestral(remuneracionComputable, gratificacionProyectada, regimenLaboral, mesesSemestre);

        PlanillaDetalle d = new PlanillaDetalle();
        d.setPlanilla(p);
        d.setEmpleado(empleado);
        d.setContrato(contrato);
        d.setModalidad(contrato.getModalidad().name());
        d.setRegimenPensionario(regimenPension.name());
        d.setRegimenLaboral(regimenLaboral.getCodigo());
        d.setRemuneracionBasica(basica);
        d.setAsignacionFamiliar(asigFamiliar);
        d.setHorasExtras(horas);
        d.setMontoHorasExtras(montoHe);
        d.setDiasComputados(diasComputados);
        d.setDiasNoLaborados(diasAus);
        d.setDescuentoAusencias(descAus);
        d.setOnp(pension.onp());
        d.setAfpAporte(pension.afpAporte());
        d.setAfpComision(pension.afpComision());
        d.setAfpSeguro(pension.afpSeguro());
        d.setQuintaCategoria(quinta);
        d.setEssalud(essalud);
        d.setBruto(bruto);
        d.setNeto(neto);
        d.setGratificacionProyectada(gratificacionProyectada);
        d.setCtsProyectado(ctsProyectado);
        return d;
    }

    private RegimenPensionario resolverRegimen(Contrato contrato, boolean colaborador) {
        if (!colaborador) {
            return RegimenPensionario.NINGUNO;
        }
        return contrato.getRegimenPensionario() != null
                ? contrato.getRegimenPensionario()
                : RegimenPensionario.ONP;
    }

    /** Días del mes en que el contrato estuvo vigente, con tope en los días del mes computable. */
    private BigDecimal diasComputadosEnMes(Contrato contrato, LocalDate desde, LocalDate hasta, BigDecimal diasMes) {
        LocalDate ini = contrato.getFechaInicio().isAfter(desde) ? contrato.getFechaInicio() : desde;
        LocalDate fin = contrato.getFechaFin() != null && contrato.getFechaFin().isBefore(hasta)
                ? contrato.getFechaFin() : hasta;
        if (fin.isBefore(ini)) {
            return CERO;
        }
        long dias = fin.toEpochDay() - ini.toEpochDay() + 1;
        return BigDecimal.valueOf(dias).min(diasMes).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal horasExtras(Integer idEmpleado, LocalDate desde, LocalDate hasta) {
        return horaExtraRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudHoraExtraDesc(idEmpleado).stream()
                .filter(h -> h.getEstado() == EstadoSolicitud.APROBADO)
                .filter(h -> h.getFecha() != null && !h.getFecha().isBefore(desde) && !h.getFecha().isAfter(hasta))
                .map(SolicitudHoraExtra::getCantidadHoras)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal diasNoLaborados(Integer idEmpleado, LocalDate desde, LocalDate hasta) {
        long dias = 0;
        for (SolicitudPermiso s : permisoRepository.findByEmpleado_IdEmpleadoOrderByIdSolicitudPermisoDesc(idEmpleado)) {
            if (!cuentaComoAusenciaDescontable(s)) {
                continue;
            }
            LocalDate ini = s.getFechaInicio().isBefore(desde) ? desde : s.getFechaInicio();
            LocalDate fin = s.getFechaFin().isAfter(hasta) ? hasta : s.getFechaFin();
            if (fin.isBefore(ini)) {
                continue;
            }
            dias += fin.toEpochDay() - ini.toEpochDay() + 1;
        }
        return BigDecimal.valueOf(dias).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Ausencia descontable: permisos aprobados que no justifican asistencia (p. ej. particular),
     * o descanso médico rechazado (inasistencia injustificada según BPMN).
     */
    private boolean cuentaComoAusenciaDescontable(SolicitudPermiso s) {
        if (s.getTipoPermiso() == null) {
            return false;
        }
        boolean justifica = Boolean.TRUE.equals(s.getTipoPermiso().getJustificaAsistencia())
                || Boolean.TRUE.equals(s.getTipoPermiso().getEsVacaciones());
        if (s.getEstado() == EstadoSolicitud.APROBADO) {
            return !justifica;
        }
        // Descanso médico rechazado → inasistencia injustificada con descuento
        return s.getEstado() == EstadoSolicitud.RECHAZADO
                && "SALUD".equalsIgnoreCase(s.getTipoPermiso().getCodigo());
    }

    private AsientoContable generarAsiento(Planilla p) {
        AsientoContable a = new AsientoContable();
        a.setCodigo(String.format("%s-%d-%02d", parametros.texto("codigo_asiento_prefijo"), p.getAnio(), p.getMes()));
        a.setPlanilla(p);
        a.setFecha(YearMonth.of(p.getAnio(), p.getMes()).atEndOfMonth());
        a.setGlosa("Planilla de remuneraciones " + periodo(p.getAnio(), p.getMes()));
        a.setEstado(EstadoAsiento.CONTABILIZADO);
        addLineaUso(a, "SUELDOS", p.getTotalBruto(), CERO);
        addLineaUso(a, "ESSALUD_GASTO", p.getTotalAportes(), CERO);
        BigDecimal onp = CERO;
        BigDecimal afp = CERO;
        BigDecimal quinta = CERO;
        BigDecimal ausencias = CERO;
        for (PlanillaDetalle d : detalleRepository.findByPlanilla_IdPlanillaOrderByIdDetalleAsc(p.getIdPlanilla())) {
            onp = onp.add(d.getOnp());
            afp = afp.add(d.totalAfp());
            quinta = quinta.add(d.getQuintaCategoria());
            ausencias = ausencias.add(d.getDescuentoAusencias());
        }
        addLineaUso(a, "ONP_POR_PAGAR", CERO, onp);
        addLineaUso(a, "AFP_POR_PAGAR", CERO, afp);
        addLineaUso(a, "QUINTA_POR_PAGAR", CERO, quinta);
        addLineaUso(a, "ESSALUD_POR_PAGAR", CERO, p.getTotalAportes());
        addLineaUso(a, "REMU_POR_PAGAR", CERO, p.getTotalNeto());
        addLineaUso(a, "DESC_AUSENCIAS", CERO, ausencias);
        a.setTotalDebe(p.getTotalBruto().add(p.getTotalAportes()));
        a.setTotalHaber(onp.add(afp).add(quinta).add(p.getTotalAportes()).add(p.getTotalNeto()).add(ausencias));
        return a;
    }

    private void addLineaUso(AsientoContable a, String uso, BigDecimal debe, BigDecimal haber) {
        if ((debe == null || debe.signum() == 0) && (haber == null || haber.signum() == 0)) {
            return;
        }
        CuentaContable c = cuentaRepository.findByUsoIgnoreCase(uso)
                .filter(item -> Boolean.TRUE.equals(item.getActivo()))
                .orElseThrow(() -> DomainException.badRequest(
                        "Asigne una cuenta contable activa con uso «" + uso + "» en Maestros › Cuentas contables"));
        addLinea(a, c.getCodigo(), c.getNombre(), debe, haber);
    }

    private void addLinea(AsientoContable a, String cuenta, String nombre, BigDecimal debe, BigDecimal haber) {
        if ((debe == null || debe.signum() == 0) && (haber == null || haber.signum() == 0)) {
            return;
        }
        AsientoLinea l = new AsientoLinea();
        l.setCuenta(cuenta);
        l.setNombreCuenta(nombre);
        l.setDebe(nz(debe));
        l.setHaber(nz(haber));
        a.addLinea(l);
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? CERO : v.setScale(2, RoundingMode.HALF_UP);
    }

    private Planilla buscar(Integer id) {
        return planillaRepository.findById(id).orElseThrow(() -> DomainException.notFound("Planilla no encontrada"));
    }

    private String periodo(Integer anio, Integer mes) {
        String nombre = java.time.Month.of(mes).getDisplayName(TextStyle.FULL, Locale.forLanguageTag(parametros.texto("locale")));
        return Character.toUpperCase(nombre.charAt(0)) + nombre.substring(1) + " " + anio;
    }

    private PlanillaResponse toResponse(Planilla p, List<PlanillaDetalle> detalles) {
        return new PlanillaResponse(
                p.getIdPlanilla(), p.getAnio(), p.getMes(), periodo(p.getAnio(), p.getMes()),
                p.getEstado(), p.getTotalBruto(), p.getTotalDescuentos(), p.getTotalAportes(), p.getTotalNeto(),
                p.getObservaciones(), p.getFechaCalculo(), p.getFechaCierre(),
                detalles.stream().map(this::toDetalle).toList()
        );
    }

    private PlanillaDetalleResponse toDetalle(PlanillaDetalle d) {
        return new PlanillaDetalleResponse(
                d.getIdDetalle(), d.getEmpleado().getIdEmpleado(), d.getEmpleado().nombreCompleto(),
                d.getModalidad(), d.getRegimenPensionario(), d.getRegimenLaboral(),
                d.getRemuneracionBasica(), d.getAsignacionFamiliar(),
                d.getHorasExtras(), d.getMontoHorasExtras(),
                d.getDiasComputados(), d.getDiasNoLaborados(), d.getDescuentoAusencias(),
                d.getOnp(), d.getAfpAporte(), d.getAfpComision(), d.getAfpSeguro(), d.totalAfp(),
                d.getQuintaCategoria(), d.getEssalud(), d.getBruto(), d.getNeto(),
                d.getGratificacionProyectada(), d.getCtsProyectado()
        );
    }

    private AsientoResponse toAsiento(AsientoContable a) {
        Planilla p = a.getPlanilla();
        return new AsientoResponse(
                a.getIdAsiento(), a.getCodigo(),
                p != null ? p.getIdPlanilla() : null,
                p != null ? periodo(p.getAnio(), p.getMes()) : null,
                a.getFecha(), a.getGlosa(), a.getEstado(), a.getTotalDebe(), a.getTotalHaber(),
                a.getLineas().stream().map(l -> new AsientoLineaResponse(
                        l.getIdLinea(), l.getCuenta(), l.getNombreCuenta(), l.getDebe(), l.getHaber()
                )).toList()
        );
    }
}
