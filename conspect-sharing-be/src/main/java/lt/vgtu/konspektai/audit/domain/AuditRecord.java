package lt.vgtu.konspektai.audit.domain;

import java.time.Instant;
import java.util.UUID;

public record AuditRecord(UUID id, String actorEmail, String action, String objectType, UUID objectId,
                          String reason, Instant createdAt) {
}
