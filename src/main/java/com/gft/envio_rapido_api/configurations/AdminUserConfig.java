package com.gft.envio_rapido_api.configurations;

import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.Role;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class AdminUserConfig implements CommandLineRunner {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public void run(String... args) {
        Optional<User> admin = userRepository.findByName("admin");
        admin.ifPresentOrElse(
                user -> System.out.println("Admin já existente"),
                () -> {
                    User user = User.builder()
                            .name("admin")
                            .email("admin@admin.com")
                            .password(passwordEncoder.encode("admin123"))
                            .phone("15999999999")
                            .role(Set.of(Role.ROLE_ADMIN))
                            .build();
                    userRepository.save(user);
                }
        );
    }
}
