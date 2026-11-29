import { useCallback, useEffect, useRef, useState } from 'react';
import { Download, Eye, FileUp, Trash2 } from 'lucide-react';
import { api, http } from '../../api/client';
import { Button, Modal } from '../ui';
import { fmtDateTime } from '../../lib/format';

const ACCEPT = '.pdf,.jpg,.jpeg,.png,.webp,.doc,.docx';
const ACCEPT_TYPES = new Set([
  'application/pdf',
  'image/jpeg',
  'image/png',
  'image/webp',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
]);
const IMAGE_TYPES = new Set(['image/jpeg', 'image/png', 'image/webp']);

function fmtBytes(n) {
  const bytes = Number(n) || 0;
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function extensionOk(name = '') {
  return /\.(pdf|jpe?g|png|webp|docx?)$/i.test(name);
}

function esImagen(adj) {
  const tipo = String(adj?.contentType || '').split(';')[0].trim().toLowerCase();
  if (IMAGE_TYPES.has(tipo)) return true;
  return /\.(jpe?g|png|webp)$/i.test(adj?.nombreOriginal || '');
}

/**
 * Lista / sube / descarga adjuntos de un permiso.
 * editable: dropzone + eliminar (solicitud pendiente y dueño).
 */
export function SolicitudAdjuntos({
  idSolicitud,
  idPaso = null,
  editable = false,
  requerido = false,
  onChange
}) {
  const [items, setItems] = useState([]);
  const [previews, setPreviews] = useState({});
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [dragging, setDragging] = useState(false);
  const [previewAdj, setPreviewAdj] = useState(null);
  const fileRef = useRef(null);
  const dragDepth = useRef(0);
  const onChangeRef = useRef(onChange);
  const previewUrlsRef = useRef([]);
  onChangeRef.current = onChange;

  const base = `/api/permisos/${idSolicitud}/adjuntos`;

  const revokePreviews = useCallback(() => {
    previewUrlsRef.current.forEach((url) => URL.revokeObjectURL(url));
    previewUrlsRef.current = [];
    setPreviews({});
  }, []);

  const cargarPreviews = useCallback(async (list) => {
    revokePreviews();
    const next = {};
    await Promise.all(list.filter(esImagen).map(async (adj) => {
      try {
        const blob = await http.download(`${base}/${adj.idAdjunto}`);
        const url = URL.createObjectURL(blob);
        previewUrlsRef.current.push(url);
        next[adj.idAdjunto] = url;
      } catch {
        /* sin miniatura si falla la descarga */
      }
    }));
    setPreviews(next);
  }, [base, revokePreviews]);

  const reload = useCallback(async () => {
    if (!idSolicitud) return;
    setLoading(true);
    setError('');
    try {
      const list = await http.get(base);
      const next = Array.isArray(list) ? list : [];
      setItems(next);
      onChangeRef.current?.(next);
      await cargarPreviews(next);
    } catch (e) {
      setError(e.message);
      setItems([]);
      onChangeRef.current?.([]);
      revokePreviews();
    } finally {
      setLoading(false);
    }
  }, [base, idSolicitud, cargarPreviews, revokePreviews]);

  useEffect(() => {
    reload();
    return () => revokePreviews();
  }, [reload, revokePreviews]);

  async function subirArchivo(file) {
    if (!file || !idSolicitud || busy) return;
    if (file.size > 5 * 1024 * 1024) {
      setError('El archivo no puede superar 5 MB');
      return;
    }
    const tipo = (file.type || '').split(';')[0].trim().toLowerCase();
    if (tipo && !ACCEPT_TYPES.has(tipo) && !extensionOk(file.name)) {
      setError('Solo se admiten PDF, JPG, PNG, WEBP o Word');
      return;
    }
    setBusy(true);
    setError('');
    try {
      const data = new FormData();
      data.append('archivo', file);
      const path = idPaso ? `${base}?idPaso=${encodeURIComponent(idPaso)}` : base;
      await api(path, { method: 'POST', body: data });
      await reload();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  function onInputChange(ev) {
    const file = ev.target.files?.[0];
    ev.target.value = '';
    if (file) subirArchivo(file);
  }

  function onDragEnter(ev) {
    ev.preventDefault();
    ev.stopPropagation();
    if (!editable || busy) return;
    dragDepth.current += 1;
    setDragging(true);
  }

  function onDragLeave(ev) {
    ev.preventDefault();
    ev.stopPropagation();
    dragDepth.current = Math.max(0, dragDepth.current - 1);
    if (dragDepth.current === 0) setDragging(false);
  }

  function onDragOver(ev) {
    ev.preventDefault();
    ev.stopPropagation();
  }

  function onDrop(ev) {
    ev.preventDefault();
    ev.stopPropagation();
    dragDepth.current = 0;
    setDragging(false);
    if (!editable || busy) return;
    const file = ev.dataTransfer?.files?.[0];
    if (file) subirArchivo(file);
  }

  async function descargar(adj) {
    setError('');
    try {
      const blob = await http.download(`${base}/${adj.idAdjunto}`);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = adj.nombreOriginal || 'sustento';
      a.click();
      URL.revokeObjectURL(url);
    } catch (e) {
      setError(e.message);
    }
  }

  async function eliminar(adj) {
    if (!editable) return;
    setBusy(true);
    setError('');
    try {
      await http.delete(`${base}/${adj.idAdjunto}`);
      if (previewAdj?.idAdjunto === adj.idAdjunto) setPreviewAdj(null);
      await reload();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  const previewUrl = previewAdj ? previews[previewAdj.idAdjunto] : null;

  return (
    <div className="mt-6 border-t border-line pt-5">
      <div>
        <p className="text-sm font-semibold text-navy">Sustento / adjuntos</p>
        <p className="mt-0.5 text-xs text-muted">
          PDF, JPG, PNG, WEBP o Word · máx. 5 MB
          {requerido ? ' · obligatorio para completar este paso' : ''}
        </p>
      </div>

      {editable && (
        <button
          type="button"
          disabled={busy}
          onClick={() => fileRef.current?.click()}
          onDragEnter={onDragEnter}
          onDragLeave={onDragLeave}
          onDragOver={onDragOver}
          onDrop={onDrop}
          className={[
            'mt-3 flex w-full flex-col items-center justify-center gap-2 rounded-xl border-2 border-dashed px-4 py-8 text-center transition',
            dragging
              ? 'border-navy bg-navy/5 text-navy'
              : 'border-line bg-surface text-slate-600 hover:border-navy/40 hover:bg-white',
            busy ? 'cursor-wait opacity-60' : 'cursor-pointer'
          ].join(' ')}
        >
          <span className={`grid h-11 w-11 place-items-center rounded-full ${dragging ? 'bg-navy text-white' : 'bg-white text-navy ring-1 ring-line'}`}>
            <FileUp size={20} />
          </span>
          <span className="text-sm font-medium text-navy">
            {busy ? 'Subiendo archivo…' : dragging ? 'Suelta el archivo aquí' : 'Arrastra el certificado o CITT aquí'}
          </span>
          <span className="text-xs text-muted">
            {busy ? 'Espera un momento' : 'o haz clic para seleccionar un archivo'}
          </span>
          <input
            ref={fileRef}
            type="file"
            accept={ACCEPT}
            hidden
            disabled={busy}
            onChange={onInputChange}
          />
        </button>
      )}

      {error && <p className="mt-3 text-sm text-danger">{error}</p>}

      {loading ? (
        <p className="mt-3 text-sm text-muted">Cargando adjuntos…</p>
      ) : items.length === 0 ? (
        !editable && (
          <p className="mt-3 rounded-lg bg-surface px-3 py-2.5 text-sm text-muted ring-1 ring-line">
            Sin adjuntos en esta solicitud.
          </p>
        )
      ) : (
        <ul className="mt-3 space-y-2">
          {items.map((adj) => {
            const thumb = previews[adj.idAdjunto];
            const imagen = esImagen(adj);
            return (
              <li
                key={adj.idAdjunto}
                className="flex flex-wrap items-center gap-3 rounded-lg border border-line px-3 py-2.5"
              >
                {imagen && thumb ? (
                  <button
                    type="button"
                    className="h-14 w-14 shrink-0 overflow-hidden rounded-md ring-1 ring-line"
                    onClick={() => setPreviewAdj(adj)}
                    title="Ver imagen"
                  >
                    <img src={thumb} alt={adj.nombreOriginal} className="h-full w-full object-cover" />
                  </button>
                ) : (
                  <span className="grid h-14 w-14 shrink-0 place-items-center rounded-md bg-surface text-[10px] font-semibold uppercase text-muted ring-1 ring-line">
                    {imagen ? 'IMG' : 'FILE'}
                  </span>
                )}
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm font-medium text-navy">{adj.nombreOriginal}</p>
                  <p className="text-[11px] text-muted">
                    {fmtBytes(adj.tamanioBytes)}
                    {adj.usuarioCarga ? ` · ${adj.usuarioCarga}` : ''}
                    {adj.fechaCarga ? ` · ${fmtDateTime(adj.fechaCarga)}` : ''}
                  </p>
                </div>
                <div className="flex shrink-0 gap-1">
                  {imagen && thumb && (
                    <Button type="button" variant="secondary" className="!px-2.5 !py-1.5" onClick={() => setPreviewAdj(adj)} title="Previsualizar">
                      <Eye size={14} />
                    </Button>
                  )}
                  <Button type="button" variant="secondary" className="!px-2.5 !py-1.5" onClick={() => descargar(adj)} title="Descargar">
                    <Download size={14} />
                  </Button>
                  {editable && (
                    <Button
                      type="button"
                      variant="danger"
                      className="!px-2.5 !py-1.5"
                      disabled={busy}
                      onClick={() => eliminar(adj)}
                      title="Eliminar"
                    >
                      <Trash2 size={14} />
                    </Button>
                  )}
                </div>
              </li>
            );
          })}
        </ul>
      )}

      {previewAdj && previewUrl && (
        <Modal title={previewAdj.nombreOriginal} onClose={() => setPreviewAdj(null)} wide>
          <div className="flex justify-center bg-surface p-2 sm:p-4">
            <img
              src={previewUrl}
              alt={previewAdj.nombreOriginal}
              className="max-h-[70vh] w-auto max-w-full rounded-md object-contain"
            />
          </div>
          <div className="mt-4 flex flex-wrap justify-end gap-2">
            <Button type="button" variant="secondary" onClick={() => descargar(previewAdj)}>
              <Download size={16} /> Descargar
            </Button>
            <Button type="button" onClick={() => setPreviewAdj(null)}>Cerrar</Button>
          </div>
        </Modal>
      )}
    </div>
  );
}
