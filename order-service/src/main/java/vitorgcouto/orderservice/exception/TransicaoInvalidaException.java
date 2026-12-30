package vitorgcouto.orderservice.exception;

import vitorgcouto.orderservice.entity.StatusPedido;

public class TransicaoInvalidaException extends RuntimeException {
    public TransicaoInvalidaException(StatusPedido atual, StatusPedido novo) {
        super("Não é possível ir de " + atual + " para " + novo);
    }
}
