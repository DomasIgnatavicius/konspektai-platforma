package lt.vgtu.konspektai.material.repository;

import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.material.entity.StoredFileEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFileEntity, UUID> {

    Optional<StoredFileEntity> findByMaterialId(UUID materialId);
}
