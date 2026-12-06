package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.UniversityEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversityRepository extends JpaRepository<UniversityEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);
}
