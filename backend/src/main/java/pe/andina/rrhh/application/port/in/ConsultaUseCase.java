package pe.andina.rrhh.application.port.in;

import java.util.List;
import pe.andina.rrhh.application.dto.AuditoriaResponse;
import pe.andina.rrhh.application.dto.HistorialResponse;

public interface ConsultaUseCase {
    List<AuditoriaResponse> auditoria();
    List<HistorialResponse> trazabilidad();
}
