package lt.vgtu.konspektai.moderation.service;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.account.service.AccountService;
import lt.vgtu.konspektai.assessments.domain.Assessment;
import lt.vgtu.konspektai.assessments.service.AssessmentService;
import lt.vgtu.konspektai.audit.service.AuditService;
import lt.vgtu.konspektai.material.domain.CommentSummary;
import lt.vgtu.konspektai.material.domain.MaterialStatus;
import lt.vgtu.konspektai.material.domain.MaterialSummary;
import lt.vgtu.konspektai.material.service.MaterialService;
import lt.vgtu.konspektai.moderation.domain.Decision;
import lt.vgtu.konspektai.moderation.domain.NewReport;
import lt.vgtu.konspektai.moderation.domain.ReportDecision;
import lt.vgtu.konspektai.moderation.domain.ReportDetails;
import lt.vgtu.konspektai.moderation.domain.ReportQueue;
import lt.vgtu.konspektai.moderation.domain.ReportReason;
import lt.vgtu.konspektai.moderation.domain.ReportStatus;
import lt.vgtu.konspektai.moderation.domain.TargetType;
import lt.vgtu.konspektai.moderation.entity.ContentReportEntity;
import lt.vgtu.konspektai.moderation.entity.ModerationEntityMapper;
import lt.vgtu.konspektai.moderation.repository.ContentReportRepository;
import lt.vgtu.konspektai.notification.service.NotificationService;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.NotFoundException;
import lt.vgtu.konspektai.shared.UserDataContributor;
import lt.vgtu.konspektai.shared.UserPrincipal;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pranešimų apie turinį pateikimas ir nagrinėjimas. Pranešimo nagrinėjimas turi atskirą eigą
 * ir savaime nekeičia medžiagos būsenos – ją keičia tik administratoriaus sprendimas.
 */
@Service
@Transactional
@Order(60)
@RequiredArgsConstructor
public class ModerationService implements UserDataContributor {

    private final ContentReportRepository reports;
    private final ModerationEntityMapper mapper;
    private final MaterialService materialService;
    private final AssessmentService assessmentService;
    private final AccountService accountService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final Clock clock;

    /** @return nuoroda, į kurią grąžinamas vartotojas */
    public String report(UserPrincipal reporter, NewReport request) {
        TargetType type = request.targetType();
        UUID targetId = request.targetId();
        ReportReason reason = request.reason();
        String explanation = request.explanation();
        if (type == null || targetId == null) {
            throw new BusinessException("Nenurodytas pranešimo objektas.");
        }
        if (reason == null) {
            throw new BusinessException("Nurodykite pranešimo priežastį.");
        }
        if (explanation != null && explanation.length() > 1000) {
            throw new BusinessException("Paaiškinimas per ilgas (daugiausia 1000 simbolių).");
        }
        ContentReportEntity report = new ContentReportEntity();
        String back;
        switch (type) {
            case MATERIAL -> {
                MaterialSummary m = materialService.find(targetId).filter(MaterialSummary::published)
                        .orElseThrow(() -> new NotFoundException("Medžiaga nebepasiekiama."));
                report.setMaterialId(m.id());
                back = "/materials/" + m.id();
            }
            case COMMENT -> {
                CommentSummary c = materialService.findComment(targetId).filter(CommentSummary::visible)
                        .orElseThrow(() -> new NotFoundException("Komentaras nerastas."));
                report.setCommentId(c.id());
                back = "/materials/" + c.materialId();
            }
            case ASSESSMENT -> {
                Assessment a = assessmentService.find(targetId)
                        .filter(Assessment::isGroup)
                        .filter(x -> assessmentService.canView(reporter.id(), x))
                        .orElseThrow(() -> new NotFoundException("Grupės atsiskaitymas nerastas."));
                report.setAssessmentId(a.id());
                back = "/calendar/" + a.id();
            }
            default -> throw new IllegalStateException();
        }
        report.setReporterId(reporter.id());
        report.setReason(reason);
        report.setExplanation(explanation == null || explanation.isBlank() ? null : explanation.trim());
        report.setStatus(ReportStatus.PENDING);
        report.setCreatedAt(clock.instant());
        reports.save(report);
        return back;
    }

    @Transactional(readOnly = true)
    public ReportQueue queue() {
        return new ReportQueue(rows(reports.findByStatusOrderByCreatedAtAsc(ReportStatus.PENDING)),
                rows(reports.findTop50ByStatusOrderByReviewedAtDesc(ReportStatus.RESOLVED)));
    }

    @Transactional(readOnly = true)
    public ReportDetails detail(UUID id) {
        return rows(List.of(load(id))).getFirst();
    }

    /** Administratoriaus sprendimas (PA15): palikti, pašalinti arba perduoti atsiskaitymo autoriui. */
    public void decide(UUID reportId, UserPrincipal admin, Decision request) {
        ReportDecision decision = request.decision();
        String reason = request.reason();
        if (decision == ReportDecision.REMOVE && !request.confirmRemoval()) {
            throw new BusinessException("Pašalinimą reikia patvirtinti pažymint langelį.");
        }
        ContentReportEntity report = load(reportId);
        if (report.getStatus() == ReportStatus.RESOLVED) {
            throw new BusinessException("Pranešimas jau išnagrinėtas.");
        }
        if (decision == null) {
            throw new BusinessException("Pasirinkite sprendimą.");
        }
        if (reason == null || reason.isBlank()) {
            throw new BusinessException("Nurodykite sprendimo priežastį.");
        }
        switch (report.targetType()) {
            case MATERIAL -> {
                if (decision == ReportDecision.FORWARD) throw new BusinessException("Medžiagos pranešimo perduoti negalima.");
                if (decision == ReportDecision.REMOVE) materialService.removeByModeration(report.getMaterialId());
            }
            case COMMENT -> {
                if (decision == ReportDecision.FORWARD) throw new BusinessException("Komentaro pranešimo perduoti negalima.");
                if (decision == ReportDecision.REMOVE) materialService.removeCommentByModeration(report.getCommentId());
            }
            default -> {
                if (decision == ReportDecision.REMOVE) {
                    throw new BusinessException("Grupės atsiskaitymą pataiso jį įvedęs studentas – pasirinkite „Perduoti autoriui“.");
                }
                if (decision == ReportDecision.FORWARD) {
                    assessmentService.find(report.getAssessmentId()).ifPresent(a -> notificationService.notify(a.authorId(),
                            "Gautas pranešimas apie netikslų atsiskaitymą „" + a.title() + "“: " + reason.trim()
                                    + ". Pataisykite informaciją.", "/calendar/" + a.id()));
                }
            }
        }
        report.setStatus(ReportStatus.RESOLVED);
        report.setDecision(decision);
        report.setDecisionReason(reason.trim());
        report.setReviewerId(admin.id());
        report.setReviewedAt(clock.instant());
        notificationService.notify(report.getReporterId(),
                "Jūsų pranešimas išnagrinėtas. Sprendimas: " + decision.getLabel() + ".", null);
        auditService.record(admin, "REPORT_" + decision.name(), report.targetType().name(), report.targetId(), reason.trim());
    }

    @Override
    public String section() {
        return "contentReports";
    }

    @Override
    @Transactional(readOnly = true)
    public Object export(UUID userId) {
        return reports.findByReporterId(userId).stream()
                .map(r -> Map.of("target", r.targetType().name(), "reason", r.getReason().name(), "status", r.getStatus().name()))
                .toList();
    }

    @Override
    public void erase(UUID userId) {
        // Pranešimai lieka moderavimo istorijai; pranešėjas anonimizuojamas kartu su paskyra.
    }

    private ContentReportEntity load(UUID id) {
        return reports.findById(id).orElseThrow(() -> new NotFoundException("Pranešimas nerastas."));
    }

    private List<ReportDetails> rows(List<ContentReportEntity> list) {
        Map<UUID, String> names = accountService.displayNames(list.stream()
                .flatMap(r -> java.util.stream.Stream.of(r.getReporterId(), r.getReviewerId()))
                .filter(java.util.Objects::nonNull).toList());
        return list.stream().map(r -> {
            String title;
            String preview = null;
            String link;
            switch (r.targetType()) {
                case MATERIAL -> {
                    MaterialSummary m = materialService.find(r.getMaterialId()).orElse(null);
                    title = m == null ? "—" : m.title() + (m.status() == MaterialStatus.REMOVED ? " (pašalinta)" : "");
                    preview = m == null ? null : m.description();
                    link = "/materials/" + r.getMaterialId();
                }
                case COMMENT -> {
                    CommentSummary c = materialService.findComment(r.getCommentId()).orElse(null);
                    title = "Komentaras" + (c != null && !c.visible() ? " (pašalintas)" : "");
                    preview = c == null ? null : c.body();
                    link = c == null ? null : "/materials/" + c.materialId() + "#comments";
                }
                default -> {
                    Assessment a = assessmentService.find(r.getAssessmentId()).orElse(null);
                    title = a == null ? "—" : "Atsiskaitymas „" + a.title() + "“";
                    link = null;
                }
            }
            return new ReportDetails(mapper.toDomain(r), title, preview, link, names.get(r.getReporterId()),
                    r.getReviewerId() == null ? null : names.get(r.getReviewerId()));
        }).toList();
    }

}
