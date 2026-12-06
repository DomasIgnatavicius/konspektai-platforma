package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.StudyProgramEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyProgramRepository extends JpaRepository<StudyProgramEntity, UUID> {

    boolean existsByUniversityIdAndNameIgnoreCase(UUID universityId, String name);
}
