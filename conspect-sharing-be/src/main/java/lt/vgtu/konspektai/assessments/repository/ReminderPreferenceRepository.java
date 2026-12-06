package lt.vgtu.konspektai.assessments.repository;

import java.util.UUID;

import lt.vgtu.konspektai.assessments.entity.ReminderPreferenceEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderPreferenceRepository extends JpaRepository<ReminderPreferenceEntity, UUID> {
}
