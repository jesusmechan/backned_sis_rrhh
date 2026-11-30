package pe.andina.rrhh.application.port.in;

import java.util.List;
import pe.andina.rrhh.application.dto.CesarOrganigramaRequest;
import pe.andina.rrhh.application.dto.OrganigramaAreaResponse;
import pe.andina.rrhh.application.dto.OrganigramaNodoResponse;
import pe.andina.rrhh.application.dto.OrganigramaResponse;
import pe.andina.rrhh.application.dto.PromoverOrganigramaRequest;
import pe.andina.rrhh.application.dto.ReasignarOrganigramaRequest;

public interface OrganigramaUseCase {
    OrganigramaResponse arbol(boolean incluirInactivos);
    List<OrganigramaAreaResponse> areas(boolean incluirInactivos);
    OrganigramaNodoResponse equipo(Integer idEmpleado, boolean incluirInactivos);
    OrganigramaResponse reasignar(ReasignarOrganigramaRequest request);
    OrganigramaResponse promover(PromoverOrganigramaRequest request);
    OrganigramaResponse cesar(CesarOrganigramaRequest request);
}
