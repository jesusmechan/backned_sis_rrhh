package pe.andina.rrhh.application.port.in;

import java.util.List;
import java.util.Map;
import pe.andina.rrhh.application.dto.AfpItem;
import pe.andina.rrhh.application.dto.CatalogoItem;
import pe.andina.rrhh.application.dto.CatalogoValorItem;
import pe.andina.rrhh.application.dto.IdNombre;
import pe.andina.rrhh.application.dto.PermisoFuncionalItem;
import pe.andina.rrhh.application.dto.RegimenLaboralItem;
import pe.andina.rrhh.application.dto.TipoPermisoItem;

public interface CatalogoUseCase {
    List<IdNombre> areas();
    List<IdNombre> cargos();
    List<IdNombre> horarios();
    List<TipoPermisoItem> tiposPermiso();
    List<CatalogoItem> roles();
    List<PermisoFuncionalItem> permisosFuncionales();
    List<Map<String, String>> parametros();
    Map<String, String> configuracionPublica();
    Map<String, List<CatalogoValorItem>> valores();
    List<AfpItem> afps();
    List<RegimenLaboralItem> regimenesLaborales();
}
