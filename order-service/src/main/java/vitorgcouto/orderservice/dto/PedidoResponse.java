package vitorgcouto.orderservice.dto;

import vitorgcouto.orderservice.entity.StatusPedido;

import java.time.LocalDateTime;

public record PedidoResponse(
        long id,
        String produto,
        String endereco,
        StatusPedido status,
        LocalDateTime dataPedido
) {
}
