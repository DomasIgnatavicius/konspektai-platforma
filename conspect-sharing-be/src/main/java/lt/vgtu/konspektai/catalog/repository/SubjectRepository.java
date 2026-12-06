package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.SubjectEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<SubjectEntity, UUID> {

    boolean existsByProgramIdAndNameIgnoreCase(UUID programId, String name);
}
