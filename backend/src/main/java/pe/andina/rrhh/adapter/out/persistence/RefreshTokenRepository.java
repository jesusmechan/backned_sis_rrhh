package pe.andina.rrhh.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.andina.rrhh.application.port.out.RefreshTokenPort;
import pe.andina.rrhh.domain.model.RefreshToken;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer>, RefreshTokenPort {
    Optional<RefreshToken> findByTokenAndRevocadoFalse(String token);

    List<RefreshToken> findByUsuario_IdUsuarioAndRevocadoFalse(Integer idUsuario);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            delete from RefreshToken r
            where r.revocado = true or r.fechaExpiracion < :limite
            """)
    long deleteByRevocadoTrueOrFechaExpiracionBefore(@Param("limite") OffsetDateTime limite);
}
