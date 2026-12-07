package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.Liquidacion;

import java.util.List;

@Repository
public interface LiquidacionRepository extends JpaRepository<Liquidacion, String> {

    List<Liquidacion> findByGrupoIdAndEliminadoFalse(String grupoId);
}
