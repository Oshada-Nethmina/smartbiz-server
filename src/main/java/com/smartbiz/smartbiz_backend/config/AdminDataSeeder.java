package com.smartbiz.smartbiz_backend.config;

import com.smartbiz.smartbiz_backend.entity.Admin;
import com.smartbiz.smartbiz_backend.repository.AdminRepo;
import com.smartbiz.smartbiz_backend.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first admin from app.admin.email and app.admin.password.
 * Does nothing once any admin exists.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminDataSeeder implements CommandLineRunner {

    private final AdminRepo adminRepo;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String email;

    @Value("${app.admin.password:}")
    private String password;

    @Override
    public void run(String @NonNull ... args) {
        if (adminRepo.count() > 0) {
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            log.warn("No admin account exists. Set app.admin.email and app.admin.password to create one.");
            return;
        }
        if (userRepo.existsByEmail(email)) {
            log.warn("First admin not created: app.admin.email already belongs to a business user.");
            return;
        }
        adminRepo.save(Admin.builder()
                .name("Administrator")
                .email(email)
                .password(passwordEncoder.encode(password))
                .build());
        log.info("First admin account created");
    }
}
