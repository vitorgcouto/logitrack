package vitorgcouto.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vitorgcouto.orderservice.entity.Pedido;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioId(Long usuarioId);
}
