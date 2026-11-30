package pe.andina.rrhh.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.andina.rrhh.application.port.out.RefreshTokenPort;

import java.time.OffsetDateTime;

/**
 * Tareas de mantenimiento preventivo del API (limpieza de tokens).
 */
@Service
public class MantenimientoService {

    private static final Logger log = LoggerFactory.getLogger(MantenimientoService.class);

    private final RefreshTokenPort refreshTokenPort;

    public MantenimientoService(RefreshTokenPort refreshTokenPort) {
        this.refreshTokenPort = refreshTokenPort;
    }

    /**
     * Elimina refresh tokens revocados o vencidos.
     * Cron diario a las 03:00 (America/Lima).
     */
    @Scheduled(cron = "0 0 3 * * *", zone = "America/Lima")
    @Transactional
    public void limpiarRefreshTokensVencidos() {
        long eliminados = refreshTokenPort.deleteByRevocadoTrueOrFechaExpiracionBefore(OffsetDateTime.now());
        log.info("Mantenimiento: refresh tokens eliminados={}", eliminados);
    }
}
