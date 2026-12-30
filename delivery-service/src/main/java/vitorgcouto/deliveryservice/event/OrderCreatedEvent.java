package vitorgcouto.deliveryservice.event;

public record OrderCreatedEvent(Long pedidoId, Long usuarioId, String produto, String endereco, String criadoEm) {
}
