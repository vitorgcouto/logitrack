package vitorgcouto.authservice.service;

import org.springframework.stereotype.Service;
import vitorgcouto.authservice.client.UserClient;
import vitorgcouto.authservice.dto.LoginRequest;
import vitorgcouto.authservice.dto.TokenResponse;

@Service
public class LoginService {

    private final UserClient userClient;
    private final JwtService jwtService;

    public LoginService(UserClient userClient, JwtService jwtService) {
        this.userClient = userClient;
        this.jwtService = jwtService;
    }
    public TokenResponse login(LoginRequest loginRequest) {
        var usuarioValidadoResponse = userClient.validar(loginRequest);
        var token = jwtService.gerar(usuarioValidadoResponse);
        return new TokenResponse(token);
    }
}
