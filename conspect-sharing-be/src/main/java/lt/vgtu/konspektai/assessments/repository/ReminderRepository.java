package lt.vgtu.konspektai.assessments.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.assessments.domain.ReminderStatus;
import lt.vgtu.konspektai.assessments.entity.ReminderEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<ReminderEntity, UUID> {

    boolean existsByDedupKey(String dedupKey);

    List<ReminderEntity> findByStatusOrderByScheduledForAsc(ReminderStatus status);

    List<ReminderEntity> findByUserId(UUID userId);

    long countByAssessmentIdAndUserId(UUID assessmentId, UUID userId);

    void deleteByUserId(UUID userId);
}
