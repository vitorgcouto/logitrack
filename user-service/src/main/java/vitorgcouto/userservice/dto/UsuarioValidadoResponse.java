package vitorgcouto.userservice.dto;

import vitorgcouto.userservice.entity.Role;

public record UsuarioValidadoResponse (
        Long id,
        String email,
        Role role
){
}
