package lt.vgtu.konspektai.audit.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public class AuditEntryEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID actorId;
    private String actorEmail;
    private String action;
    private String objectType;
    private UUID objectId;
    private String reason;
    private Instant createdAt;
}
