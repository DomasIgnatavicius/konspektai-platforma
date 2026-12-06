package lt.vgtu.konspektai.assessments.entity;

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
import lt.vgtu.konspektai.assessments.domain.ReminderChannel;
import lt.vgtu.konspektai.assessments.domain.ReminderStatus;

/** Konkretaus priminimo siuntimo užduotis ir jos būsena (7.8 pav.). */
@Entity
@Table(name = "reminder")
@Getter
@Setter
@NoArgsConstructor
public class ReminderEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID userId;
    private UUID assessmentId;
    private int assessmentVersion;

    @Enumerated(EnumType.STRING)
    private ReminderChannel channel;

    private int minutesBefore;
    private Instant scheduledFor;

    @Enumerated(EnumType.STRING)
    private ReminderStatus status;

    /** Gavėjas + atsiskaitymas + versija + kanalas + intervalas – užtikrina vienkartinį siuntimą. */
    private String dedupKey;
    private int attempts;
    private String providerId;
    private Instant sentAt;
    private String lastError;
}
