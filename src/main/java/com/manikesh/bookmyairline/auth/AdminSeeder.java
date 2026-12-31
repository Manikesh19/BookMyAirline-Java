package com.manikesh.bookmyairline.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_EMAIL and ADMIN_PASSWORD, when both are set. */
@Component
public class AdminSeeder implements ApplicationRunner {
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final String email;
    private final String password;

    public AdminSeeder(UserAccountRepository users, PasswordEncoder passwords,
                       @Value("${app.admin-email:}") String email,
                       @Value("${app.admin-password:}") String password) {
        this.users = users;
        this.passwords = passwords;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!email.isBlank() && !password.isBlank() && !users.existsByEmail(email)) {
            users.save(new UserAccount(email, passwords.encode(password), UserAccount.Role.ADMIN));
        }
    }
}
