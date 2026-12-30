package vitorgcouto.orderservice.event;

public record OrderStatusChangedEvent(Long pedidoId, Long usuarioId, String status, String ocorridoEm) {
}
