package lt.vgtu.konspektai.moderation.dto;

import lt.vgtu.konspektai.moderation.domain.ReportDecision;

public record DecisionRequest(ReportDecision decision, String reason, boolean confirmRemoval) {
}
