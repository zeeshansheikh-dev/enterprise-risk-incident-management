package com.sjec.erims.config;

import com.sjec.erims.domain.Role;
import com.sjec.erims.domain.User;
import com.sjec.erims.repository.RoleRepository;
import com.sjec.erims.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

/** Seeds the three roles and, if there are no users yet, a first administrator. */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roles;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminUsername, adminEmail, adminPassword;

    public DataInitializer(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                           @Value("${app.admin.username}") String adminUsername,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword) {
        this.roles = roles; this.users = users; this.encoder = encoder;
        this.adminUsername = adminUsername; this.adminEmail = adminEmail; this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        for (String name : List.of("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_EMPLOYEE"))
            if (roles.findByName(name).isEmpty()) roles.save(new Role(name));

        if (users.count() == 0) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPasswordHash(encoder.encode(adminPassword));
            admin.setRole(roles.findByName("ROLE_ADMIN").orElseThrow());
            admin.setActive(true);
            users.save(admin);
            log.info("Created initial administrator '{}' ({}). Change this password after first login.", adminUsername, adminEmail);
        }
    }
}
