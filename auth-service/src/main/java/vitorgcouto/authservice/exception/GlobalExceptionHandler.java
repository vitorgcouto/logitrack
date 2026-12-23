package vitorgcouto.authservice.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CredencialInvalidaException.class)
    public ResponseEntity<Map<String, String>> credencialInvalida(CredencialInvalidaException e) {
        return ResponseEntity.status(401)
                .body(Map.of("erro", e.getMessage()));
    }
}