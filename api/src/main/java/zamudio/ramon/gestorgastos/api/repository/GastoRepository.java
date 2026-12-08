package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.Gasto;

import java.time.Instant;
import java.util.List;

@Repository
public interface GastoRepository extends JpaRepository<Gasto, String> {

    List<Gasto> findByGrupoIdAndEliminadoFalse(String grupoId);

    List<Gasto> findByUsuarioIdAndGrupoIdIsNullAndFechaModificacionAfter(String usuarioId, Instant desde);

    List<Gasto> findByUsuarioIdAndGrupoIdIsNull(String usuarioId);
}
