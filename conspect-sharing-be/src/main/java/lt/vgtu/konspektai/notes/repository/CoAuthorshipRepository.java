package lt.vgtu.konspektai.notes.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.notes.domain.CoAuthorStatus;
import lt.vgtu.konspektai.notes.entity.CoAuthorshipEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CoAuthorshipRepository extends JpaRepository<CoAuthorshipEntity, UUID> {

    Optional<CoAuthorshipEntity> findByNoteIdAndUserId(UUID noteId, UUID userId);

    boolean existsByNoteIdAndUserIdAndStatus(UUID noteId, UUID userId, CoAuthorStatus status);

    List<CoAuthorshipEntity> findByNoteIdOrderByInvitedAtAsc(UUID noteId);

    List<CoAuthorshipEntity> findByUserIdAndStatus(UUID userId, CoAuthorStatus status);

    List<CoAuthorshipEntity> findByUserId(UUID userId);

    void deleteByNoteId(UUID noteId);

    void deleteByUserId(UUID userId);
}
