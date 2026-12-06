package lt.vgtu.konspektai.moderation.dto;

import java.time.Instant;
import java.util.UUID;

public record ReportResponse(UUID id, String targetType, String targetTitle, String targetPreview, String targetLink,
                             String reason, String reasonLabel, String explanation, String status, String decision,
                             String decisionLabel, String decisionReason, String reporterName, String reviewerName,
                             Instant createdAt, Instant reviewedAt) {
}
