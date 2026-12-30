package vitorgcouto.deliveryservice.dto;

public record EntregadorResponse(Long id, Long usuarioId, String nome, boolean disponivel) {
}
