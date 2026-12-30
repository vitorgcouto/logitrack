package vitorgcouto.deliveryservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vitorgcouto.deliveryservice.entity.Entrega;
import vitorgcouto.deliveryservice.entity.StatusEntrega;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {
    Optional<Entrega> findByPedidoId(Long pedidoId);

    List<Entrega> findByEntregadorId(Long entregadorId);

    Optional<Entrega> findFirstByStatusOrderByIdAsc(StatusEntrega status);
}
