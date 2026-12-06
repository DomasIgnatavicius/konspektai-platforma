package lt.vgtu.konspektai.moderation.entity;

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
import lt.vgtu.konspektai.moderation.domain.ReportDecision;
import lt.vgtu.konspektai.moderation.domain.ReportReason;
import lt.vgtu.konspektai.moderation.domain.ReportStatus;
import lt.vgtu.konspektai.moderation.domain.TargetType;

/** Pranešimas apie turinį (Pranesimas_apie_turini): užpildytas tik vienas objekto raktas. */
@Entity
@Table(name = "content_report")
@Getter
@Setter
@NoArgsConstructor
public class ContentReportEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID reporterId;
    private UUID materialId;
    private UUID commentId;
    private UUID assessmentId;

    @Enumerated(EnumType.STRING)
    private ReportReason reason;

    private String explanation;

    @Enumerated(EnumType.STRING)
    private ReportStatus status;

    @Enumerated(EnumType.STRING)
    private ReportDecision decision;

    private String decisionReason;
    private UUID reviewerId;
    private Instant createdAt;
    private Instant reviewedAt;

    public TargetType targetType() {
        if (materialId != null) {
            return TargetType.MATERIAL;
        }
        return commentId != null ? TargetType.COMMENT : TargetType.ASSESSMENT;
    }

    public UUID targetId() {
        if (materialId != null) {
            return materialId;
        }
        return commentId != null ? commentId : assessmentId;
    }
}
