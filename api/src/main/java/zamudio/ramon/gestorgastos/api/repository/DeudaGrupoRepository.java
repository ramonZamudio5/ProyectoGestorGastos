package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.DeudaGrupo;

import jakarta.persistence.LockModeType;
import java.util.List;

@Repository
public interface DeudaGrupoRepository extends JpaRepository<DeudaGrupo, String> {

    List<DeudaGrupo> findByGrupoIdAndEliminadoFalse(String grupoId);

    @Query("""
            SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END
            FROM DeudaGrupo d
            WHERE d.grupoId = :grupoId
              AND d.eliminado = false
              AND d.saldada = false
              AND (d.miembroDeudorId = :miembroId OR d.miembroAcreedorId = :miembroId)
            """)
    boolean existeDeudaPendienteDelMiembro(@Param("grupoId") String grupoId,
                                           @Param("miembroId") String miembroId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT d FROM DeudaGrupo d
            WHERE d.grupoId = :grupoId
              AND d.miembroDeudorId = :deudorId
              AND d.miembroAcreedorId = :acreedorId
              AND d.eliminado = false
              AND d.saldada = false
            ORDER BY d.creadoEn ASC
            """)
    List<DeudaGrupo> bloquearDeudasPendientes(@Param("grupoId") String grupoId,
                                              @Param("deudorId") String miembroDeudorId,
                                              @Param("acreedorId") String miembroAcreedorId);
}
