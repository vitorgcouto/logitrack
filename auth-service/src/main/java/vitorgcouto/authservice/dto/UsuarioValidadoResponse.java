package vitorgcouto.authservice.dto;

public record UsuarioValidadoResponse(
        Long id,
        String email,
        String role
) {
}
