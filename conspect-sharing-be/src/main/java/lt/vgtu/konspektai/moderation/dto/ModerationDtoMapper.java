package lt.vgtu.konspektai.moderation.dto;

import lt.vgtu.konspektai.moderation.domain.Decision;
import lt.vgtu.konspektai.moderation.domain.NewReport;
import lt.vgtu.konspektai.moderation.domain.ReportDetails;
import lt.vgtu.konspektai.moderation.domain.ReportQueue;
import lt.vgtu.konspektai.moderation.domain.ReportReason;
import lt.vgtu.konspektai.shared.BusinessException;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** API užklausos → domeno modeliai ir domeno modeliai → API atsakymai. */
@Mapper
public interface ModerationDtoMapper {

    NewReport toDomain(ReportRequest request);

    Decision toDomain(DecisionRequest request);

    @Mapping(target = "id", source = "report.id")
    @Mapping(target = "targetType", source = "report.targetType")
    @Mapping(target = "reason", source = "report.reason")
    @Mapping(target = "reasonLabel", source = "report.reason.label")
    @Mapping(target = "explanation", source = "report.explanation")
    @Mapping(target = "status", source = "report.status")
    @Mapping(target = "decision", source = "report.decision")
    @Mapping(target = "decisionLabel", source = "report.decision.label")
    @Mapping(target = "decisionReason", source = "report.decisionReason")
    @Mapping(target = "createdAt", source = "report.createdAt")
    @Mapping(target = "reviewedAt", source = "report.reviewedAt")
    ReportResponse toResponse(ReportDetails details);

    ReportListResponse toResponse(ReportQueue queue);

    /** Tuščia priežastis – {@code null} (patikrinama servise), nežinoma – klaida vartotojui. */
    default ReportReason toReason(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ReportReason.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Neteisinga priežastis.");
        }
    }
}
