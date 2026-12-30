package vitorgcouto.deliveryservice.dto;

import vitorgcouto.deliveryservice.entity.StatusEntrega;

import java.time.LocalDateTime;

public record EntregaResponse(Long id, Long pedidoId, Long entregadorId, StatusEntrega status, LocalDateTime criadaEm) {
}
