package vitorgcouto.orderservice.dto;

import jakarta.validation.constraints.NotBlank;

public record PedidoRequest(
        @NotBlank String produto,
        @NotBlank String endereco
) {
}
