package vitorgcouto.trackingservice.security;

import org.springframework.security.core.Authentication;

public final class AuthUtil {

    private AuthUtil() {
    }

    /** O id do usuário vem de dentro do token (subject), nunca do JSON enviado pelo cliente. */
    public static Long userId(Authentication auth) {
        return Long.valueOf(auth.getName());
    }

    public static boolean temRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }
}
