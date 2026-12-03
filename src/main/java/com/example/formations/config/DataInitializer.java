package com.example.formations.config;

import com.example.formations.entities.AppRole;
import com.example.formations.entities.AppUser;
import com.example.formations.repository.RoleRepository;
import com.example.formations.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(String... args) {
        AppRole roleUser = roles.findByName("USER").orElseGet(() -> roles.save(new AppRole(null, "USER")));
        AppRole roleAdmin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new AppRole(null, "ADMIN")));

        createIfAbsent("alice", "alice123", roleUser);
        createIfAbsent("admin", "admin123", roleUser, roleAdmin);
    }

    private void createIfAbsent(String username, String rawPassword, AppRole... userRoles) {
        if (users.existsByUsername(username)) return;
        AppUser u = new AppUser();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));   // toujours encoder !
        u.getRoles().addAll(List.of(userRoles));
        users.save(u);
    }
}
