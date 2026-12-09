package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.LimitePresupuesto;
import zamudio.ramon.gestorgastos.api.model.enums.CategoriaPresupuesto;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface LimitePresupuestoRepository extends JpaRepository<LimitePresupuesto, String> {

    List<LimitePresupuesto> findByUsuarioId(String usuarioId);

    Optional<LimitePresupuesto> findByUsuarioIdAndCategoria(String usuarioId, CategoriaPresupuesto categoria);

    List<LimitePresupuesto> findByUsuarioIdAndFechaModificacionAfter(String usuarioId, Instant desde);
}
