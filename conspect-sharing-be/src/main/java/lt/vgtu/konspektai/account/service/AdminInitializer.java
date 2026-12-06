package lt.vgtu.konspektai.account.service;

import java.time.Clock;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.account.entity.UserAccountEntity;
import lt.vgtu.konspektai.account.repository.UserAccountRepository;
import lt.vgtu.konspektai.shared.Role;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sukuria pirmąjį administratorių. Slaptažodis imamas iš {@code APP_ADMIN_PASSWORD};
 * jei jis nenurodytas, sugeneruojamas atsitiktinis ir vieną kartą parodomas žurnale.
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        String password = adminPassword;
        boolean generated = password == null || password.isBlank();
        if (generated) {
            password = UUID.randomUUID().toString().substring(0, 16);
        }
        UserAccountEntity admin = new UserAccountEntity();
        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setDisplayName("Administratorius");
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setStatus(AccountStatus.ACTIVE);
        admin.setTimezone(AccountService.DEFAULT_TIMEZONE);
        admin.setCreatedAt(clock.instant());
        users.save(admin);
        if (generated) {
            log.warn("Sukurtas administratorius {} su sugeneruotu slaptažodžiu: {} (pakeiskite jį prisijungę)",
                    admin.getEmail(), password);
        } else {
            log.info("Sukurtas administratorius {}", admin.getEmail());
        }
    }
}
