package lt.vgtu.konspektai.moderation.domain;

import java.util.UUID;

public record NewReport(TargetType targetType, UUID targetId, ReportReason reason, String explanation) {
}
