package vitorgcouto.orderservice.event;

public record OrderCreatedEvent(Long pedidoId, Long usuarioId, String produto, String endereco, String criadoEm) {
}
