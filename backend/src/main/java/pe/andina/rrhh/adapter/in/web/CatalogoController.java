package pe.andina.rrhh.adapter.in.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.andina.rrhh.application.dto.AfpItem;
import pe.andina.rrhh.application.dto.CatalogoItem;
import pe.andina.rrhh.application.dto.CatalogoValorItem;
import pe.andina.rrhh.application.dto.IdNombre;
import pe.andina.rrhh.application.dto.PermisoFuncionalItem;
import pe.andina.rrhh.application.dto.RegimenLaboralItem;
import pe.andina.rrhh.application.dto.TipoPermisoItem;
import pe.andina.rrhh.application.port.in.CatalogoUseCase;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogos")
@Tag(name = "Catálogos", description = "Listas de selección, valores de catálogo, AFP, regímenes y parámetros")
public class CatalogoController {

    private final CatalogoUseCase catalogoService;

    public CatalogoController(CatalogoUseCase catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/areas")
    public List<IdNombre> areas() { return catalogoService.areas(); }

    @GetMapping("/cargos")
    public List<IdNombre> cargos() { return catalogoService.cargos(); }

    @GetMapping("/horarios")
    public List<IdNombre> horarios() { return catalogoService.horarios(); }

    @GetMapping("/tipos-permiso")
    public List<TipoPermisoItem> tiposPermiso() { return catalogoService.tiposPermiso(); }

    @GetMapping("/roles")
    public List<CatalogoItem> roles() { return catalogoService.roles(); }

    @GetMapping("/permisos-funcionales")
    public List<PermisoFuncionalItem> permisos() { return catalogoService.permisosFuncionales(); }

    @GetMapping("/parametros")
    public List<Map<String, String>> parametros() { return catalogoService.parametros(); }

    @GetMapping("/valores")
    public Map<String, List<CatalogoValorItem>> valores() { return catalogoService.valores(); }

    @GetMapping("/afps")
    public List<AfpItem> afps() { return catalogoService.afps(); }

    @GetMapping("/regimenes-laborales")
    public List<RegimenLaboralItem> regimenesLaborales() { return catalogoService.regimenesLaborales(); }
}
