import { useNavigate, useParams } from 'react-router-dom';
import { BackLink } from '../components/ui';
import { SolicitudAdjuntos } from '../components/solicitud/SolicitudAdjuntos';
import { SolicitudAcciones, SolicitudVista } from '../components/solicitud/SolicitudVista';
import { useSolicitudDetalle } from '../lib/useSolicitudDetalle';
import { hhmm } from '../lib/format';

export function PermisoDetalle() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { detalle, historial, loading, error, ok, saving, cancelar } = useSolicitudDetalle('/api/permisos', id);
  const pasoCarga = (detalle?.pasos || []).find(
    (p) => p.estado === 'EN_CURSO' && (p.tipoActividad === 'CARGA' || p.requiereAdjunto)
  );

  return (
    <div>
      <BackLink to="/permisos">Permisos</BackLink>

      <div className="mb-6 flex flex-col gap-4 border-b border-line pb-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <p className="text-[11px] font-semibold uppercase tracking-[0.16em] text-slate-500">Trámites</p>
          <h1 className="page-title mt-1">Solicitud de permiso</h1>
          {detalle && (
            <p className="mt-2 text-sm text-muted">
              {detalle.tipoPermiso}
              <span className="mx-1.5 text-slate-300">·</span>
              <span className="font-medium text-navy">#{detalle.idSolicitudPermiso}</span>
            </p>
          )}
        </div>
        <SolicitudAcciones
          detalle={detalle}
          saving={saving}
          onCancel={cancelar}
          onDuplicar={() => navigate('/permisos/nuevo', {
            state: {
              duplicar: {
                idEmpleado: detalle.idEmpleado ? String(detalle.idEmpleado) : '',
                idTipoPermiso: detalle.idTipoPermiso ? String(detalle.idTipoPermiso) : '',
                fechaInicio: detalle.fechaInicio || '',
                fechaFin: detalle.fechaFin || '',
                horaInicio: hhmm(detalle.horaInicio),
                horaFin: hhmm(detalle.horaFin),
                motivo: detalle.motivo || ''
              }
            }
          })}
        />
      </div>

      {detalle?.requiereCanjeCitt && (
        <p className="mb-4 rounded-lg bg-slate-100 px-3 py-2 text-sm text-slate-700">
          El descanso supera el umbral de canje CITT ante EsSalud. RR. HH. debe tramitar el canje del certificado particular.
        </p>
      )}

      <SolicitudVista
        detalle={detalle}
        historial={historial}
        tipoSolicitud="PERMISO"
        subtitle={detalle?.tipoPermiso}
        loading={loading}
        error={error}
        ok={ok}
        extra={detalle?.idSolicitudPermiso ? (
          <SolicitudAdjuntos
            idSolicitud={detalle.idSolicitudPermiso}
            idPaso={pasoCarga?.idPasoSolicitud || null}
            editable={detalle.estado === 'PENDIENTE'}
            requerido={Boolean(pasoCarga?.requiereAdjunto)}
          />
        ) : null}
      />
    </div>
  );
}
