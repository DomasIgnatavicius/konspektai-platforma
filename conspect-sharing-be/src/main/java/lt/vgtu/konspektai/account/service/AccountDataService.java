package lt.vgtu.konspektai.account.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.account.entity.UserAccountEntity;
import lt.vgtu.konspektai.account.repository.OneTimeTokenRepository;
import lt.vgtu.konspektai.account.repository.UserAccountRepository;
import lt.vgtu.konspektai.catalog.service.CatalogService;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.NotFoundException;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asmens duomenų eksportas ir paskyros ištrynimas (GDPR, 12NFR) per visų modulių {@link UserDataContributor}.
 * Atskirta nuo {@link AccountService}, nes moduliai, teikiantys duomenis, patys naudoja {@code AccountService}.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AccountDataService {

    private final UserAccountRepository users;
    private final OneTimeTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final CatalogService catalogService;
    private final List<UserDataContributor> contributors;

    @Transactional(readOnly = true)
    public Map<String, Object> export(UUID userId) {
        UserAccountEntity user = get(userId);
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> account = new LinkedHashMap<>();
        account.put("id", user.getId().toString());
        account.put("email", user.getEmail());
        account.put("displayName", user.getDisplayName());
        account.put("role", user.getRole().name());
        account.put("program", catalogService.programName(user.getProgramId()).orElse(null));
        account.put("timezone", user.getTimezone());
        account.put("createdAt", user.getCreatedAt().toString());
        data.put("account", account);
        contributors.forEach(c -> data.put(c.section(), c.export(userId)));
        return data;
    }

    /**
     * Paskyros ištrynimas (12NFR): visi moduliai pašalina privačius duomenis,
     * o paskyros įrašas anonimizuojamas – viešo turinio autorystė lieka be asmens duomenų.
     */
    public void deleteAccount(UUID userId, String password) {
        UserAccountEntity user = get(userId);
        if (password == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException("Neteisingas slaptažodis – paskyra neištrinta.");
        }
        contributors.forEach(c -> c.erase(userId));
        tokens.deleteByUserId(userId);
        user.setEmail("deleted-" + userId + "@deleted.invalid");
        user.setDisplayName(AccountService.DELETED_NAME);
        user.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setProgramId(null);
        user.setStatus(AccountStatus.DELETED);
        log.info("Paskyra {} ištrinta ir anonimizuota", userId);
    }

    private UserAccountEntity get(UUID userId) {
        return users.findById(userId)
                .filter(u -> u.getStatus() != AccountStatus.DELETED)
                .orElseThrow(() -> new NotFoundException("Paskyra nerasta."));
    }
}
