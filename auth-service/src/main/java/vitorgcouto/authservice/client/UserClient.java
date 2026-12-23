package vitorgcouto.authservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import vitorgcouto.authservice.dto.LoginRequest;
import vitorgcouto.authservice.dto.UsuarioValidadoResponse;
import vitorgcouto.authservice.exception.CredencialInvalidaException;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(@Value("${logitrack.user-service-url}") String userServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();
    }

    public UsuarioValidadoResponse validar(LoginRequest loginRequest) {
        return restClient.post()
                .uri("/users/validar")
                .body(loginRequest)
                .retrieve()
                .onStatus(status -> status.value() == 401,(request, response) -> {
                    throw new CredencialInvalidaException("Usuário ou senha inválidos");
                })
                .body(UsuarioValidadoResponse.class);
    }
}
