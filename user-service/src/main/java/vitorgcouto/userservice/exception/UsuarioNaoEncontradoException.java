package vitorgcouto.userservice.exception;

public class UsuarioNaoEncontradoException extends RuntimeException {
    public UsuarioNaoEncontradoException(Long id) {
        super("Usuário " + id + " não encontrado");
    }
}
