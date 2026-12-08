package zamudio.ramon.gestorgastos.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import zamudio.ramon.gestorgastos.api.model.entity.TarjetaPago;

import java.time.Instant;
import java.util.List;

@Repository
public interface TarjetaPagoRepository extends JpaRepository<TarjetaPago, String> {

    List<TarjetaPago> findByUsuarioId(String usuarioId);

    List<TarjetaPago> findByUsuarioIdAndFechaModificacionAfter(String usuarioId, Instant desde);
}
