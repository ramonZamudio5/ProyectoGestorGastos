package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.Grupo;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, String> {

    Optional<Grupo> findByCodigoInvitacionIgnoreCaseAndEliminadoFalse(String codigoInvitacion);

    boolean existsByCodigoInvitacionIgnoreCase(String codigoInvitacion);

    @Query("""
            SELECT g FROM Grupo g
            WHERE g.eliminado = false
              AND g.id IN (
                  SELECT m.grupoId FROM MiembroGrupo m
                  WHERE m.usuarioId = :usuarioId AND m.eliminado = false
              )
            ORDER BY g.nombre ASC
            """)
    List<Grupo> findGruposDeUsuario(@Param("usuarioId") String usuarioId);
}
