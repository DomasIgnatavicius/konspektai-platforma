package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.StudyGroupEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyGroupRepository extends JpaRepository<StudyGroupEntity, UUID> {

    boolean existsByProgramIdAndNameIgnoreCase(UUID programId, String name);
}
