package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.DeudaGrupo;

@Repository
public interface DeudaGrupoRepository extends JpaRepository<DeudaGrupo,String> {
}
