package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.LimitePresupuesto;

import java.time.Instant;
import java.util.List;

@Repository
public interface LimitePresupuestoRepository extends JpaRepository<LimitePresupuesto, String> {

    List<LimitePresupuesto> findByUsuarioId(String usuarioId);

    List<LimitePresupuesto> findByUsuarioIdAndFechaModificacionAfter(String usuarioId, Instant desde);
}
