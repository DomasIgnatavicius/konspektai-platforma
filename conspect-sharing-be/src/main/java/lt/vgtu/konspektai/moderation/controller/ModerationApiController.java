package lt.vgtu.konspektai.moderation.controller;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.moderation.dto.DecisionRequest;
import lt.vgtu.konspektai.moderation.dto.ModerationDtoMapper;
import lt.vgtu.konspektai.moderation.dto.ReportListResponse;
import lt.vgtu.konspektai.moderation.dto.ReportRequest;
import lt.vgtu.konspektai.moderation.dto.ReportResponse;
import lt.vgtu.konspektai.moderation.dto.ReportedResponse;
import lt.vgtu.konspektai.moderation.service.ModerationService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Pranešimai apie netinkamą turinį (PA7) ir jų nagrinėjimas (PA15). */
@RestController
@RequiredArgsConstructor
public class ModerationApiController {

    private final ModerationService moderationService;
    private final ModerationDtoMapper mapper;

    @PostMapping("/api/reports")
    public ReportedResponse report(@AuthenticationPrincipal UserPrincipal me, @RequestBody ReportRequest body) {
        String back = moderationService.report(me, mapper.toDomain(body));
        return new ReportedResponse("Pranešimas pateiktas administratoriui.", back);
    }

    @GetMapping("/api/admin/reports")
    public ReportListResponse list() {
        return mapper.toResponse(moderationService.queue());
    }

    @GetMapping("/api/admin/reports/{id}")
    public ReportResponse detail(@PathVariable UUID id) {
        return mapper.toResponse(moderationService.detail(id));
    }

    @PostMapping("/api/admin/reports/{id}/decision")
    public MessageResponse decide(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                  @RequestBody DecisionRequest body) {
        moderationService.decide(id, me, mapper.toDomain(body));
        return new MessageResponse("Sprendimas užregistruotas.");
    }
}
