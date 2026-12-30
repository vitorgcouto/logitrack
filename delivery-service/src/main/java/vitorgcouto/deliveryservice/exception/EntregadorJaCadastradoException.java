package vitorgcouto.deliveryservice.exception;

public class EntregadorJaCadastradoException extends RuntimeException {
    public EntregadorJaCadastradoException(Long usuarioId) {
        super("Já existe entregador para o usuário " + usuarioId);
    }
}
