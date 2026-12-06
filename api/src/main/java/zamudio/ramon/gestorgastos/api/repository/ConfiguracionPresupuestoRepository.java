package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.ConfiguracionPresupuesto;

@Repository
public interface ConfiguracionPresupuestoRepository  extends JpaRepository<ConfiguracionPresupuesto, String> {
}
