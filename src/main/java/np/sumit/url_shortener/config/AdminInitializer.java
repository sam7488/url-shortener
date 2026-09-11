package np.sumit.url_shortener.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import np.sumit.url_shortener.entity.ERole;
import np.sumit.url_shortener.entity.Role;
import np.sumit.url_shortener.entity.User;
import np.sumit.url_shortener.exception.RoleNotFoundException;
import np.sumit.url_shortener.repository.RoleRepository;
import np.sumit.url_shortener.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase() {

        return args -> {
            if (!userRepository.existsByEmail(adminEmail)) {
                User user = new User();

                user.setEmail(adminEmail);
                user.setPassword(passwordEncoder.encode(adminPassword));

                Role role = roleRepository.findByName(ERole.ADMIN)
                                .orElseThrow(() ->
                                        new RoleNotFoundException(
                                                "Role with name " + ERole.ADMIN +" not found"
                                        )
                                );

                user.setRole(role);

                userRepository.save(user);

                log.info("Admin with email {} has been created", adminEmail);
            }
        };
    }
}
