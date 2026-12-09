package com.reqtrace.config;

import com.reqtrace.model.User;
import com.reqtrace.model.enums.Role;
import com.reqtrace.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Map<String, String> defaultPasswords = Map.of(
                "admin", "Admin@123",
                "analyst", "Analyst@123",
                "tester", "Tester@123"
        );

        defaultPasswords.forEach((username, rawPassword) ->
            userRepository.findByUsernameIgnoreCase(username).ifPresentOrElse(user -> {
                if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
                    user.setPasswordHash(passwordEncoder.encode(rawPassword));
                    userRepository.save(user);
                }
            }, () -> {
                User user = new User();
                user.setUsername(username);
                user.setEmail(username + "@reqtrace.io");
                user.setFullName(username.substring(0, 1).toUpperCase() + username.substring(1) + " User");
                user.setRole(Role.valueOf(username.toUpperCase()));
                user.setPasswordHash(passwordEncoder.encode(rawPassword));
                user.setActive(true);
                userRepository.save(user);
            })
        );
    }
}
