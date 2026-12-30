package vitorgcouto.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vitorgcouto.userservice.dto.CredenciaisRequest;
import vitorgcouto.userservice.dto.UserRequest;
import vitorgcouto.userservice.dto.UserResponse;
import vitorgcouto.userservice.dto.UsuarioValidadoResponse;
import vitorgcouto.userservice.entity.Role;
import vitorgcouto.userservice.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** Público: cria um usuário CLIENTE. */
    @PostMapping
    public ResponseEntity<UserResponse> criar(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    /** Só ADMIN: cadastra um usuário com perfil ENTREGADOR. */
    @PostMapping("/entregadores")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> criarEntregador(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.criarComPapel(request, Role.ENTREGADOR));
    }

    /** Chamado pelo auth-service para conferir e-mail e senha. */
    @PostMapping("/validar")
    public ResponseEntity<UsuarioValidadoResponse> validar(@Valid @RequestBody CredenciaisRequest request) {
        return ResponseEntity.ok(userService.validar(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> listar() {
        return userService.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse buscar(@PathVariable Long id) {
        return userService.buscarPorId(id);
    }
}
