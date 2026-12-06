package lt.vgtu.konspektai.catalog.repository;

import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.MaterialTypeEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialTypeRepository extends JpaRepository<MaterialTypeEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);
}
