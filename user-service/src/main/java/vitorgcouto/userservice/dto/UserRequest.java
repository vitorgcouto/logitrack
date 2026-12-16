package vitorgcouto.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank String nome,
        @Email @NotBlank String email,
        @NotBlank @Size (min = 6) String senha
) {}
