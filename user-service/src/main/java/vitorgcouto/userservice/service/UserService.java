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
import vitorgcouto.userservice.repository.UserRepository;

@Service
public class UserService {

    private static final String MSG = "Usuário ou senha inválidos";
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException("Email já cadastrado");
        }
        User user = new User();
        user.setNome(request.nome());
        user.setEmail(request.email());

        user.setSenha(passwordEncoder.encode(request.senha()));
        user.setRole(Role.CLIENTE);
        User savedUser = userRepository.save(user);
        return new UserResponse(savedUser.getId(), savedUser.getNome(), savedUser.getEmail(), savedUser.getRole());
    }

    public UsuarioValidadoResponse validar(CredenciaisRequest request){
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new CredencialInvalidaException(MSG));

        if (!passwordEncoder.matches(request.senha(), user.getSenha())) {
            throw new CredencialInvalidaException(MSG);
        }

        return new UsuarioValidadoResponse(user.getId(), user.getEmail(), user.getRole());
    }

}