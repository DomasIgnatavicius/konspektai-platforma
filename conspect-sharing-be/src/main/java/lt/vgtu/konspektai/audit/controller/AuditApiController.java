package lt.vgtu.konspektai.audit.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.audit.dto.AuditDtoMapper;
import lt.vgtu.konspektai.audit.dto.AuditEntryResponse;
import lt.vgtu.konspektai.audit.service.AuditService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Administracinių veiksmų žurnalas. */
@RestController
@RequiredArgsConstructor
public class AuditApiController {

    private final AuditService auditService;
    private final AuditDtoMapper mapper;

    @GetMapping("/api/admin/audit")
    public List<AuditEntryResponse> audit() {
        return mapper.toResponses(auditService.recent(200));
    }
}
