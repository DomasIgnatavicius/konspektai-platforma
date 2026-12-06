package lt.vgtu.konspektai.audit.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.audit.domain.AuditRecord;
import lt.vgtu.konspektai.audit.entity.AuditEntityMapper;
import lt.vgtu.konspektai.audit.repository.AuditEntryRepository;
import lt.vgtu.konspektai.shared.UserPrincipal;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditEntryRepository repository;
    private final AuditEntityMapper mapper;
    private final Clock clock;

    @Transactional
    public void record(UserPrincipal actor, String action, String objectType, UUID objectId, String reason) {
        repository.save(mapper.toEntity(
                new AuditRecord(UUID.randomUUID(), actor.email(), action, objectType, objectId, reason, clock.instant()),
                actor.id()));
    }

    @Transactional(readOnly = true)
    public List<AuditRecord> recent(int limit) {
        return mapper.toRecords(repository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit)));
    }
}
