package vitorgcouto.authservice.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vitorgcouto.authservice.dto.UsuarioValidadoResponse;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long minutosDeExpiracao;

    public JwtService(@Value("${logitrack.token.secret}") String segredo,
                      @Value("${logitrack.token.expiracao-minutos}") long minutosDeExpiracao) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.minutosDeExpiracao = minutosDeExpiracao;
    }

    public String gerar(UsuarioValidadoResponse usuario) {
        Instant agora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.id()))
                .claim("role", usuario.role())
                .issuedAt(Date.from(agora))
                .expiration(Date.from(agora.plusSeconds(minutosDeExpiracao * 60)))
                .signWith(chave)
                .compact();
    }
}
