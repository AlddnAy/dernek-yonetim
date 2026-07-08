package com.dernek.yonetim.infrastructure.security;

import com.dernek.yonetim.domain.entity.AppUser;
import com.dernek.yonetim.domain.entity.UserRole;
import com.dernek.yonetim.infrastructure.persistence.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Veritabanında hiç kullanıcı yoksa, yapılandırmadan ilk admin kullanıcıyı oluşturur.
 * Şifre BCrypt ile hashlenir; production'da mutlaka application.properties'teki şifreyi değiştirin.
 */
@Component
public class InitialAdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InitialAdminSeeder.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment env;

    public InitialAdminSeeder(AppUserRepository appUserRepository,
                              PasswordEncoder passwordEncoder,
                              Environment env) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.env = env;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (appUserRepository.count() > 0) {
            return;
        }
        String username = env.getProperty("dernek.auth.initial-admin-username", "admin");
        String rawPassword = env.getProperty("dernek.auth.initial-admin-password", "admin");
        if (username.isBlank() || rawPassword.isBlank()) {
            log.warn("İlk admin oluşturulamadı: dernek.auth.initial-admin-username/password boş olmamalı");
            return;
        }
        AppUser admin = new AppUser();
        admin.setUsername(username.trim());
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setRole(UserRole.ADMIN);
        appUserRepository.save(admin);
        log.info("İlk admin kullanıcı oluşturuldu: {}. Şifreyi production'da mutlaka değiştirin.", username);
    }
}
