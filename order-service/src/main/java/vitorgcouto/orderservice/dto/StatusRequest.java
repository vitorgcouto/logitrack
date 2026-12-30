package vitorgcouto.orderservice.dto;

import jakarta.validation.constraints.NotNull;
import vitorgcouto.orderservice.entity.StatusPedido;

public record StatusRequest(@NotNull StatusPedido status) {
}
