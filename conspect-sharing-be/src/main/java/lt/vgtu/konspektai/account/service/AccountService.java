package lt.vgtu.konspektai.account.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.account.domain.Profile;
import lt.vgtu.konspektai.account.domain.TokenPurpose;
import lt.vgtu.konspektai.account.domain.UserAccount;
import lt.vgtu.konspektai.account.domain.UserSummary;
import lt.vgtu.konspektai.account.entity.AccountEntityMapper;
import lt.vgtu.konspektai.account.entity.OneTimeTokenEntity;
import lt.vgtu.konspektai.account.entity.UserAccountEntity;
import lt.vgtu.konspektai.account.repository.OneTimeTokenRepository;
import lt.vgtu.konspektai.account.repository.UserAccountRepository;
import lt.vgtu.konspektai.audit.service.AuditService;
import lt.vgtu.konspektai.catalog.service.CatalogService;
import lt.vgtu.konspektai.notification.service.NotificationService;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.NotFoundException;
import lt.vgtu.konspektai.shared.Role;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.UiLinks;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registracija, el. pašto patvirtinimas, slaptažodžio atkūrimas, profilis,
 * paskyrų blokavimas ir BDAR veiksmai (1FR, 14FR, 12NFR).
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AccountService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final String DEFAULT_TIMEZONE = "Europe/Vilnius";
    /** Vardas, rodomas vietoje ištrinto vartotojo. */
    public static final String DELETED_NAME = "Ištrintas vartotojas";

    /** Profilyje siūlomos laiko juostos. */
    public static final List<String> TIMEZONES = List.of("Europe/Vilnius", "Europe/London", "Europe/Berlin",
            "Europe/Helsinki", "America/New_York", "Asia/Tokyo", "UTC");

    private final UserAccountRepository users;
    private final OneTimeTokenRepository tokens;
    private final AccountEntityMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final CatalogService catalogService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final UiLinks uiLinks;
    private final Clock clock;

    public UserAccount register(String rawEmail, String displayName, String password, UUID programId) {
        String email = normalizeEmail(rawEmail);
        String name = requireName(displayName);
        validatePassword(password);
        if (programId == null || !catalogService.programExists(programId)) {
            throw new BusinessException("Pasirinkite universitetą ir studijų programą.");
        }
        if (users.existsByEmail(email)) {
            throw new BusinessException("Šis el. pašto adresas jau užregistruotas.");
        }
        UserAccountEntity user = new UserAccountEntity();
        user.setEmail(email);
        user.setDisplayName(name);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setProgramId(programId);
        user.setRole(Role.STUDENT);
        user.setStatus(AccountStatus.PENDING);
        user.setTimezone(DEFAULT_TIMEZONE);
        user.setCreatedAt(clock.instant());
        users.save(user);

        sendVerification(user);
        return mapper.toDomain(user);
    }

    /** Pakartotinis patvirtinimo laiškas nepatvirtintai paskyrai; kitais atvejais nieko nedaroma. */
    public void resendVerification(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            return;
        }
        users.findByEmail(rawEmail.trim().toLowerCase())
                .filter(u -> u.getStatus() == AccountStatus.PENDING)
                .ifPresent(this::sendVerification);
    }

    private void sendVerification(UserAccountEntity user) {
        IssuedToken token = issueToken(user.getId(), TokenPurpose.VERIFY_EMAIL, Duration.ofHours(24));
        String link = uiLinks.to("/verify?token=" + token.value());
        notificationService.sendEmail(user.getEmail(), "Patvirtinkite el. pašto adresą",
                "Sveiki, " + user.getDisplayName() + "! Norėdami aktyvuoti paskyrą, atidarykite nuorodą: " + link,
                link, "verify:" + token.id());
    }

    public void verifyEmail(String rawToken) {
        OneTimeTokenEntity token = consume(rawToken, TokenPurpose.VERIFY_EMAIL);
        UserAccountEntity user = users.findById(token.getUserId()).orElseThrow(() -> new BusinessException("Paskyra nerasta."));
        if (user.getStatus() == AccountStatus.PENDING) {
            user.setStatus(AccountStatus.ACTIVE);
        }
    }

    public void requestPasswordReset(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            return;
        }
        users.findByEmail(rawEmail.trim().toLowerCase())
                .filter(u -> u.getStatus() == AccountStatus.ACTIVE)
                .ifPresent(user -> {
                    IssuedToken token = issueToken(user.getId(), TokenPurpose.RESET_PASSWORD, Duration.ofHours(1));
                    String link = uiLinks.to("/password/reset?token=" + token.value());
                    notificationService.sendEmail(user.getEmail(), "Slaptažodžio atkūrimas",
                            "Norėdami nustatyti naują slaptažodį, atidarykite nuorodą (galioja 1 val.): " + link,
                            link, "reset:" + token.id());
                });
    }

    public void resetPassword(String rawToken, String newPassword) {
        validatePassword(newPassword);
        OneTimeTokenEntity token = consume(rawToken, TokenPurpose.RESET_PASSWORD);
        UserAccountEntity user = users.findById(token.getUserId()).orElseThrow(() -> new BusinessException("Paskyra nerasta."));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        UserAccountEntity user = get(userId);
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("Neteisingas dabartinis slaptažodis.");
        }
        validatePassword(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    /** @return atnaujinta tapatybė saugumo kontekstui */
    public UserPrincipal updateProfile(UUID userId, String displayName, String timezone, UUID programId) {
        UserAccountEntity user = get(userId);
        user.setDisplayName(requireName(displayName));
        try {
            user.setTimezone(ZoneId.of(timezone).getId());
        } catch (Exception e) {
            throw new BusinessException("Neteisinga laiko juosta.");
        }
        if (user.getRole() == Role.STUDENT || programId != null) {
            if (programId == null || !catalogService.programExists(programId)) {
                throw new BusinessException("Pasirinkite studijų programą.");
            }
            user.setProgramId(programId);
        }
        return mapper.toPrincipal(user);
    }

    @Transactional(readOnly = true)
    public Profile profile(UUID userId) {
        UserAccountEntity a = get(userId);
        return new Profile(a.getEmail(), a.getDisplayName(), a.getTimezone(), a.getProgramId(),
                catalogService.programName(a.getProgramId()).orElse("—"), a.getRole().name(), TIMEZONES,
                catalogService.groupsOf(userId));
    }

    private UserAccountEntity get(UUID userId) {
        return users.findById(userId)
                .filter(u -> u.getStatus() != AccountStatus.DELETED)
                .orElseThrow(() -> new NotFoundException("Paskyra nerasta."));
    }

    @Transactional(readOnly = true)
    public List<UserAccount> listUsers() {
        return mapper.toDomain(users.findAllByStatusNotOrderByCreatedAtDesc(AccountStatus.DELETED));
    }

    public void setBlocked(UserPrincipal admin, UUID userId, boolean blocked, String reason) {
        if (admin.id().equals(userId)) {
            throw new BusinessException("Negalite užblokuoti savo paties paskyros.");
        }
        UserAccountEntity user = get(userId);
        if (blocked) {
            user.setStatus(AccountStatus.BLOCKED);
        } else if (user.getStatus() == AccountStatus.BLOCKED) {
            user.setStatus(AccountStatus.ACTIVE);
        }
        auditService.record(admin, blocked ? "USER_BLOCKED" : "USER_UNBLOCKED", "USER", userId, reason);
    }

    private IssuedToken issueToken(UUID userId, TokenPurpose purpose, Duration validity) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        OneTimeTokenEntity token = new OneTimeTokenEntity();
        token.setUserId(userId);
        token.setPurpose(purpose);
        token.setTokenHash(sha256(value));
        token.setExpiresAt(clock.instant().plus(validity));
        tokens.save(token);
        return new IssuedToken(token.getId(), value);
    }

    private OneTimeTokenEntity consume(String rawToken, TokenPurpose purpose) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BusinessException("Nuoroda neteisinga.");
        }
        OneTimeTokenEntity token = tokens.findByTokenHashAndPurpose(sha256(rawToken), purpose)
                .orElseThrow(() -> new BusinessException("Nuoroda neteisinga."));
        if (token.getUsedAt() != null) {
            throw new BusinessException("Nuoroda jau panaudota.");
        }
        if (token.getExpiresAt().isBefore(clock.instant())) {
            throw new BusinessException("Nuorodos galiojimas pasibaigė.");
        }
        token.setUsedAt(clock.instant());
        return token;
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessException("El. pašto adresas privalomas.");
        }
        String normalized = email.trim().toLowerCase();
        if (normalized.length() > 254 || !EMAIL.matcher(normalized).matches()) {
            throw new BusinessException("Neteisingas el. pašto adresas.");
        }
        return normalized;
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Vartotojo vardas privalomas.");
        }
        if (name.trim().length() > 200) {
            throw new BusinessException("Vartotojo vardas per ilgas.");
        }
        return name.trim();
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException("Slaptažodis turi būti bent 8 simbolių.");
        }
    }

    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record IssuedToken(UUID id, String value) {
    }

    @Transactional(readOnly = true)
    public Optional<UserSummary> findById(UUID id) {
        return id == null ? Optional.empty() : users.findById(id).map(mapper::toSummary);
    }

    @Transactional(readOnly = true)
    public Optional<UserSummary> findActiveByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return users.findByEmail(email.trim().toLowerCase()).map(mapper::toSummary).filter(UserSummary::active);
    }

    @Transactional(readOnly = true)
    public String displayName(UUID id) {
        return findById(id).map(UserSummary::displayName).orElse(DELETED_NAME);
    }

    @Transactional(readOnly = true)
    public Map<UUID, String> displayNames(Collection<UUID> ids) {
        Map<UUID, String> names = new HashMap<>();
        users.findAllById(ids.stream().distinct().toList()).forEach(u -> names.put(u.getId(), u.getDisplayName()));
        ids.forEach(id -> names.putIfAbsent(id, DELETED_NAME));
        return names;
    }
}
