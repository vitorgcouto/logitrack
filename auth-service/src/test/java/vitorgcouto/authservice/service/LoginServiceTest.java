package vitorgcouto.authservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vitorgcouto.authservice.client.UserClient;
import vitorgcouto.authservice.dto.LoginRequest;
import vitorgcouto.authservice.dto.TokenResponse;
import vitorgcouto.authservice.dto.UsuarioValidadoResponse;
import vitorgcouto.authservice.exception.CredencialInvalidaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private UserClient userClient;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private LoginService loginService;

    @Test
    void login_credenciaisValidas_devolveToken() {
        LoginRequest request = new LoginRequest("ana@teste.com", "123456");
        UsuarioValidadoResponse usuario = new UsuarioValidadoResponse(5L, "ana@teste.com", "CLIENTE");
        when(userClient.validar(request)).thenReturn(usuario);
        when(jwtService.gerar(usuario)).thenReturn("TOKEN");

        TokenResponse resposta = loginService.login(request);

        assertEquals("TOKEN", resposta.token());
    }

    @Test
    void login_credenciaisInvalidas_naoGeraToken() {
        LoginRequest request = new LoginRequest("ana@teste.com", "errada");
        when(userClient.validar(request)).thenThrow(new CredencialInvalidaException("Usuário ou senha inválidos"));

        assertThrows(CredencialInvalidaException.class, () -> loginService.login(request));
        verifyNoInteractions(jwtService);
    }
}
