package lt.vgtu.konspektai.assessments.repository;

import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.assessments.entity.ReminderOverrideEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderOverrideRepository extends JpaRepository<ReminderOverrideEntity, UUID> {

    Optional<ReminderOverrideEntity> findByUserIdAndAssessmentId(UUID userId, UUID assessmentId);

    void deleteByUserId(UUID userId);

    void deleteByAssessmentId(UUID assessmentId);
}
