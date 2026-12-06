package lt.vgtu.konspektai.account.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.shared.Role;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class UserAccountEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private String email;
    private String displayName;
    private String passwordHash;
    private UUID programId;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    private String timezone;
    private Instant createdAt;

}
