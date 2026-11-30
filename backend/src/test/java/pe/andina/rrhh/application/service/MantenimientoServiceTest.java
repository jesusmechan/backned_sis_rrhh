package pe.andina.rrhh.application.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.andina.rrhh.application.port.out.RefreshTokenPort;

import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MantenimientoServiceTest {

    @Mock
    private RefreshTokenPort refreshTokenPort;

    @InjectMocks
    private MantenimientoService mantenimientoService;

    @Test
    @DisplayName("CP-MANT-01: limpieza diaria elimina tokens vencidos o revocados")
    void limpiarRefreshTokensVencidos() {
        when(refreshTokenPort.deleteByRevocadoTrueOrFechaExpiracionBefore(any(OffsetDateTime.class)))
                .thenReturn(3L);

        mantenimientoService.limpiarRefreshTokensVencidos();

        verify(refreshTokenPort).deleteByRevocadoTrueOrFechaExpiracionBefore(any(OffsetDateTime.class));
    }
}
