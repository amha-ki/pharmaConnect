package com.pharmacaconnect.config;

import com.pharmacaconnect.entity.AccountStatus;
import com.pharmacaconnect.entity.UserEntity;
import com.pharmacaconnect.entity.UserRole;
import com.pharmacaconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdministrator implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public BootstrapAdministrator(
        UserRepository users,
        PasswordEncoder passwordEncoder,
        @Value("${app.bootstrap-admin.email:}") String email,
        @Value("${app.bootstrap-admin.password:}") String password,
        @Value("${app.bootstrap-admin.full-name:PharmaConnect Administrator}") String fullName
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                "Both BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD must be configured"
            );
        }

        var existing = users.findByEmailIgnoreCase(email.trim());
        if (existing.isPresent()) {
            if (existing.get().getRole() != UserRole.ADMINISTRATOR) {
                throw new IllegalStateException(
                    "Bootstrap administrator email is already used by a non-administrator account"
                );
            }
            return;
        }

        UserEntity administrator = new UserEntity();
        administrator.setFullName(fullName.trim());
        administrator.setEmail(email.trim().toLowerCase());
        administrator.setPasswordHash(passwordEncoder.encode(password));
        administrator.setRole(UserRole.ADMINISTRATOR);
        administrator.setStatus(AccountStatus.ACTIVE);
        users.save(administrator);
    }
}
