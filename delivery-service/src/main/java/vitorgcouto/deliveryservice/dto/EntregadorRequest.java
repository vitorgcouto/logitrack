package vitorgcouto.deliveryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntregadorRequest(@NotNull Long usuarioId, @NotBlank String nome) {
}
