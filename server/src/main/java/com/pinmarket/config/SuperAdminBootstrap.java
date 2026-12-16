package com.pinmarket.config;

import com.pinmarket.domain.User;
import com.pinmarket.repository.RoleRepository;
import com.pinmarket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@ConditionalOnProperty(
    name = "app.super-admin.bootstrap-enabled",
    havingValue = "true"
)
public class SuperAdminBootstrap implements ApplicationRunner {

    private static final String OWNER_EMAIL =
        "nguhdjohkoffiemmanuel@gmail.com";

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public SuperAdminBootstrap(
        UserRepository users,
        RoleRepository roles,
        PasswordEncoder encoder,
        @Value("${app.super-admin.email}") String email,
        @Value("${app.super-admin.bootstrap-password:}") String password
    ) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String normalized = email.trim().toLowerCase();

        if (!OWNER_EMAIL.equals(normalized)) {
            throw new IllegalStateException(
                "Super Admin bootstrap is restricted to the configured platform owner"
            );
        }

        User user = users.findByEmailIgnoreCase(normalized).orElse(null);

        if (user == null) {
            if (password == null || password.length() < 16) {
                throw new IllegalStateException(
                    "SUPER_ADMIN_BOOTSTRAP_PASSWORD must contain at least 16 characters"
                );
            }

            user = new User(
                "PinMarket Owner",
                normalized,
                encoder.encode(password)
            );
        }

        var superAdminRole = roles.findByName("SUPER_ADMIN").orElseThrow(
            () -> new IllegalStateException(
                "SUPER_ADMIN role is missing. Check Flyway migration V3."
            )
        );

        // The platform owner must have exactly one role.
        user.getRoles().removeIf(
            role -> !"SUPER_ADMIN".equals(role.getName())
        );
        user.addRole(superAdminRole);

        // Remove the owner's seller capability and orphaned seller profile.
        user.setSeller(null);

        users.save(user);

        System.getLogger(SuperAdminBootstrap.class.getName()).log(
            System.Logger.Level.INFO,
            "Protected PinMarket Super Admin bootstrap completed."
        );
    }
}
