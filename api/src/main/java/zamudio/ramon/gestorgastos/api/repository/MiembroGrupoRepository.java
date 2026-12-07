package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.MiembroGrupo;

import java.util.List;
import java.util.Optional;

@Repository
public interface MiembroGrupoRepository extends JpaRepository<MiembroGrupo, String> {

    List<MiembroGrupo> findByGrupoIdAndEliminadoFalseOrderByNombreMostrarAsc(String grupoId);

    List<MiembroGrupo> findByGrupoIdOrderByNombreMostrarAsc(String grupoId);

    Optional<MiembroGrupo> findByGrupoIdAndUsuarioIdAndEliminadoFalse(String grupoId, String usuarioId);

    boolean existsByGrupoIdAndUsuarioIdAndEliminadoFalse(String grupoId, String usuarioId);
}
