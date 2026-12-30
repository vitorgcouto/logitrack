package vitorgcouto.orderservice.entity;

public enum StatusPedido {
    CRIADO, COLETADO, EM_ROTA, ENTREGUE, CANCELADO;

    public boolean podeIrPara(StatusPedido novo) {
        return switch (this) {
            case CRIADO -> novo == COLETADO || novo == CANCELADO;
            case COLETADO -> novo == EM_ROTA;
            case EM_ROTA -> novo == ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }
}
