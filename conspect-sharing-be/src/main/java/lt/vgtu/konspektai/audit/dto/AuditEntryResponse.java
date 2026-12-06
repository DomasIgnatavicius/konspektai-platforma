package lt.vgtu.konspektai.audit.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditEntryResponse(UUID id, String actorEmail, String action, String objectType, UUID objectId,
                                 String reason, Instant createdAt) {
}
