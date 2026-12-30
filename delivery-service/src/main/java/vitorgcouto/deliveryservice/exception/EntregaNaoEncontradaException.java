package vitorgcouto.deliveryservice.exception;

public class EntregaNaoEncontradaException extends RuntimeException {
    public EntregaNaoEncontradaException(Long pedidoId) {
        super("Entrega do pedido " + pedidoId + " não encontrada");
    }
}
