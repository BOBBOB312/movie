package com.movie.auth.config;

import com.movie.auth.model.UserEntity;
import com.movie.auth.repo.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void init() {
        if (userRepository.count() > 0) {
            return;
        }

        // Admin user (username=admin, password=admin123)
        UserEntity admin = new UserEntity();
        admin.setUsername("admin");
        admin.setEmail("admin@moviehub.com");
        admin.setPasswordHash(encoder.encode("admin123"));
        admin.setRole("ROLE_ADMIN");
        userRepository.save(admin);

        // Regular users (password=123456)
        save("alice", "alice@example.com", "123456");
        save("bob", "bob@example.com", "123456");
        save("charlie", "charlie@example.com", "123456");
        save("diana", "diana@example.com", "123456");
    }

    private void save(String username, String email, String password) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(password));
        userRepository.save(user);
    }
}
