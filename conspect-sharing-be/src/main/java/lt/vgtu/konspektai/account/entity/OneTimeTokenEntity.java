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
import lt.vgtu.konspektai.account.domain.TokenPurpose;

/** Vienkartinis ribotos trukmės ženklas; duomenų bazėje saugoma tik jo maiša. */
@Entity
@Table(name = "one_time_token")
@Getter
@Setter
@NoArgsConstructor
public class OneTimeTokenEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID userId;

    @Enumerated(EnumType.STRING)
    private TokenPurpose purpose;

    private String tokenHash;
    private Instant expiresAt;
    private Instant usedAt;
}
