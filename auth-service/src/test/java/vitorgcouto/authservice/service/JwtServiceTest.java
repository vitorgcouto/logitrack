package vitorgcouto.authservice.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import vitorgcouto.authservice.dto.UsuarioValidadoResponse;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-pelo-menos-32-caracteres-ok";

    @Test
    void gerar_criaTokenComIdERole() {
        JwtService jwtService = new JwtService(SEGREDO, 60);

        String token = jwtService.gerar(new UsuarioValidadoResponse(5L, "ana@teste.com", "CLIENTE"));

        SecretKey chave = Keys.hmacShaKeyFor(SEGREDO.getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
        assertEquals("5", claims.getSubject());
        assertEquals("CLIENTE", claims.get("role", String.class));
        assertNotNull(claims.getExpiration());
    }
}
