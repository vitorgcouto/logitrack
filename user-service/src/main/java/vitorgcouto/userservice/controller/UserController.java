package vitorgcouto.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vitorgcouto.userservice.dto.CredenciaisRequest;
import vitorgcouto.userservice.dto.UserRequest;
import vitorgcouto.userservice.dto.UserResponse;
import vitorgcouto.userservice.dto.UsuarioValidadoResponse;
import vitorgcouto.userservice.service.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> cadastrar(@Valid @RequestBody UserRequest request) {
        UserResponse userResponse = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @PostMapping("/validar")
    public ResponseEntity<UsuarioValidadoResponse> validar(@Valid @RequestBody CredenciaisRequest request) {
        UsuarioValidadoResponse response = userService.validar(request);
        return ResponseEntity.ok(response);
    }

}
