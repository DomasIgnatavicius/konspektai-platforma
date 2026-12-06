package lt.vgtu.konspektai.notification.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.notification.entity.OutboundEmailEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboundEmailRepository extends JpaRepository<OutboundEmailEntity, UUID> {

    Optional<OutboundEmailEntity> findByIdempotencyKey(String idempotencyKey);

    List<OutboundEmailEntity> findTop200ByOrderByCreatedAtDesc();

    List<OutboundEmailEntity> findByRecipientOrderByCreatedAtDesc(String recipient);
}
