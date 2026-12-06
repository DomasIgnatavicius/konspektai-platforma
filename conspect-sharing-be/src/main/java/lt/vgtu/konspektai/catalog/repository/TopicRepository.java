package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.TopicEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<TopicEntity, UUID> {

    boolean existsBySubjectIdAndNameIgnoreCase(UUID subjectId, String name);
}
