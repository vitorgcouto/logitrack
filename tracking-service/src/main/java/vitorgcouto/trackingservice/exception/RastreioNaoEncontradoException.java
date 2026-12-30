package vitorgcouto.trackingservice.exception;

public class RastreioNaoEncontradoException extends RuntimeException {
    public RastreioNaoEncontradoException(Long pedidoId) {
        super("Nenhum rastreio encontrado para o pedido " + pedidoId);
    }
}
