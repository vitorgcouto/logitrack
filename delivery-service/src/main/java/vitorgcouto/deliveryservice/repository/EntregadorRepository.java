package vitorgcouto.deliveryservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vitorgcouto.deliveryservice.entity.Entregador;

import java.util.Optional;

public interface EntregadorRepository extends JpaRepository<Entregador, Long> {
    Optional<Entregador> findFirstByDisponivelTrueOrderByIdAsc();

    Optional<Entregador> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);
}
