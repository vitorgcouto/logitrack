package vitorgcouto.userservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import vitorgcouto.userservice.dto.CredenciaisRequest;
import vitorgcouto.userservice.dto.UserRequest;
import vitorgcouto.userservice.dto.UserResponse;
import vitorgcouto.userservice.dto.UsuarioValidadoResponse;
import vitorgcouto.userservice.entity.Role;
import vitorgcouto.userservice.entity.User;
import vitorgcouto.userservice.exception.CredencialInvalidaException;
import vitorgcouto.userservice.exception.EmailJaCadastradoException;
import vitorgcouto.userservice.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    @Test
    void createUser_salvaComoClienteECriptografaSenha() {
        when(userRepository.existsByEmail("ana@teste.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserResponse resposta = userService.createUser(new UserRequest("Ana", "ana@teste.com", "123456"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("HASH", captor.getValue().getSenha());
        assertEquals(Role.CLIENTE, resposta.role());
        assertEquals(1L, resposta.id());
    }

    @Test
    void createUser_emailRepetido_lancaExcecaoENaoSalva() {
        when(userRepository.existsByEmail("ana@teste.com")).thenReturn(true);

        assertThrows(EmailJaCadastradoException.class,
                () -> userService.createUser(new UserRequest("Ana", "ana@teste.com", "123456")));
        verify(userRepository, never()).save(any());
    }

    @Test
    void validar_credenciaisCorretas_devolveUsuario() {
        User user = new User();
        user.setId(5L);
        user.setEmail("ana@teste.com");
        user.setSenha("HASH");
        user.setRole(Role.ADMIN);
        when(userRepository.findByEmail("ana@teste.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "HASH")).thenReturn(true);

        UsuarioValidadoResponse resposta = userService.validar(new CredenciaisRequest("ana@teste.com", "123456"));

        assertEquals(5L, resposta.id());
        assertEquals(Role.ADMIN, resposta.role());
    }

    @Test
    void validar_senhaErrada_lancaCredencialInvalida() {
        User user = new User();
        user.setSenha("HASH");
        when(userRepository.findByEmail("ana@teste.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "HASH")).thenReturn(false);

        CredencialInvalidaException e = assertThrows(CredencialInvalidaException.class,
                () -> userService.validar(new CredenciaisRequest("ana@teste.com", "errada")));
        assertEquals("Usuário ou senha inválidos", e.getMessage());
    }

    @Test
    void validar_emailInexistente_usaMesmaMensagemDaSenhaErrada() {
        when(userRepository.findByEmail("x@teste.com")).thenReturn(Optional.empty());

        CredencialInvalidaException e = assertThrows(CredencialInvalidaException.class,
                () -> userService.validar(new CredenciaisRequest("x@teste.com", "123456")));
        assertEquals("Usuário ou senha inválidos", e.getMessage());
    }
}
