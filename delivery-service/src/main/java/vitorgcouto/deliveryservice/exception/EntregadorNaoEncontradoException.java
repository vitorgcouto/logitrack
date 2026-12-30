package vitorgcouto.deliveryservice.exception;

public class EntregadorNaoEncontradoException extends RuntimeException {
    public EntregadorNaoEncontradoException(Long usuarioId) {
        super("Entregador do usuário " + usuarioId + " não encontrado");
    }
}
