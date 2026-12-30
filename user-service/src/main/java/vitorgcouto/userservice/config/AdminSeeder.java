package vitorgcouto.userservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vitorgcouto.userservice.dto.UserRequest;
import vitorgcouto.userservice.entity.Role;
import vitorgcouto.userservice.repository.UserRepository;
import vitorgcouto.userservice.service.UserService;

/** Cria o primeiro ADMIN ao subir (sem ele ninguém conseguiria cadastrar entregadores). */
@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner criarAdminInicial(UserService service, UserRepository repository,
                                        @Value("${logitrack.admin.email}") String email,
                                        @Value("${logitrack.admin.senha}") String senha) {
        return args -> {
            if (!repository.existsByEmail(email)) {
                service.criarComPapel(new UserRequest("Administrador", email, senha), Role.ADMIN);
            }
        };
    }
}
