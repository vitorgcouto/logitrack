package vitorgcouto.userservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vitorgcouto.userservice.dto.CredenciaisRequest;
import vitorgcouto.userservice.dto.UserRequest;
import vitorgcouto.userservice.dto.UserResponse;
import vitorgcouto.userservice.dto.UsuarioValidadoResponse;
import vitorgcouto.userservice.entity.Role;
import vitorgcouto.userservice.entity.User;
import vitorgcouto.userservice.exception.CredencialInvalidaException;
import vitorgcouto.userservice.exception.EmailJaCadastradoException;
import vitorgcouto.userservice.exception.UsuarioNaoEncontradoException;
import vitorgcouto.userservice.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Cadastro público: o papel é sempre CLIENTE (quem decide é o service, não o JSON). */
    public UserResponse createUser(UserRequest request) {
        return criarComPapel(request, Role.CLIENTE);
    }

    /** Usado pelo ADMIN para cadastrar entregadores (e pelo seed do admin inicial). */
    public UserResponse criarComPapel(UserRequest request, Role role) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException("Email já está em uso.");
        }
        User user = new User();
        user.setNome(request.nome());
        user.setEmail(request.email());
        user.setSenha(passwordEncoder.encode(request.senha()));
        user.setRole(role);
        return paraResponse(userRepository.save(user));
    }

    /** Mesma mensagem para e-mail inexistente e senha errada, para não revelar quais e-mails existem. */
    public UsuarioValidadoResponse validar(CredenciaisRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new CredencialInvalidaException("Usuário ou senha inválidos"));

        if (!passwordEncoder.matches(request.senha(), user.getSenha())) {
            throw new CredencialInvalidaException("Usuário ou senha inválidos");
        }
        return new UsuarioValidadoResponse(user.getId(), user.getEmail(), user.getRole());
    }

    public UserResponse buscarPorId(Long id) {
        return userRepository.findById(id)
                .map(this::paraResponse)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }

    public List<UserResponse> listar() {
        return userRepository.findAll().stream().map(this::paraResponse).toList();
    }

    private UserResponse paraResponse(User user) {
        return new UserResponse(user.getId(), user.getNome(), user.getEmail(), user.getRole());
    }
}
