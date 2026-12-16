package vitorgcouto.userservice.dto;

import vitorgcouto.userservice.entity.Role;

public record UserResponse(Long id, String nome, String email, Role role) {
}
