package lt.vgtu.konspektai.material.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.material.entity.RatingEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<RatingEntity, UUID> {

    Optional<RatingEntity> findByMaterialIdAndUserId(UUID materialId, UUID userId);

    long countByMaterialId(UUID materialId);

    @Query("select coalesce(avg(r.score), 0) from RatingEntity r where r.materialId = :materialId")
    double averageScore(@Param("materialId") UUID materialId);

    List<RatingEntity> findByUserId(UUID userId);
}
