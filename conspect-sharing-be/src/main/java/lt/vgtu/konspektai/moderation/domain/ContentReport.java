package lt.vgtu.konspektai.moderation.domain;

import java.time.Instant;
import java.util.UUID;

/** Pranešimas apie turinį. */
public record ContentReport(UUID id, UUID reporterId, TargetType targetType, UUID targetId, ReportReason reason,
                            String explanation, ReportStatus status, ReportDecision decision, String decisionReason,
                            UUID reviewerId, Instant createdAt, Instant reviewedAt) {
}
