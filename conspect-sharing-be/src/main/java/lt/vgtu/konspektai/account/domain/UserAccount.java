package lt.vgtu.konspektai.account.domain;

import java.time.Instant;
import java.util.UUID;

import lt.vgtu.konspektai.shared.Role;

/** Vartotojo paskyra (be slaptažodžio maišos – ji nepalieka saugyklos sluoksnio). */
public record UserAccount(UUID id, String email, String displayName, UUID programId, Role role, AccountStatus status,
                          String timezone, Instant createdAt) {

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }
}
