package lt.vgtu.konspektai.audit.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.audit.entity.AuditEntryEntity;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryRepository extends JpaRepository<AuditEntryEntity, UUID> {

    List<AuditEntryEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
