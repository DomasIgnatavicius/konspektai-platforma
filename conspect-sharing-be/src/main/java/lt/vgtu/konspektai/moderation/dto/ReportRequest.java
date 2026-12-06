package lt.vgtu.konspektai.moderation.dto;

import java.util.UUID;

import lt.vgtu.konspektai.moderation.domain.TargetType;

public record ReportRequest(TargetType targetType, UUID targetId, String reason, String explanation) {
}
