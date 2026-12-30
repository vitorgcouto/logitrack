package vitorgcouto.deliveryservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/** Só LÊ e valida tokens. Quem GERA o token é o auth-service. A chave (JWT_SECRET) é a mesma em todos. */
@Service
public class JwtService {

    private final SecretKey chave;

    public JwtService(@Value("${logitrack.token.secret}") String segredo) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
    }

    /** Lança JwtException se a assinatura for inválida ou o token estiver expirado. */
    public Claims ler(String token) {
        return Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();
    }
}
