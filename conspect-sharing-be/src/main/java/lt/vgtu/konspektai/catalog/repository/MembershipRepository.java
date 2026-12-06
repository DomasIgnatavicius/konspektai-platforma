package lt.vgtu.konspektai.catalog.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.catalog.entity.MembershipEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<MembershipEntity, UUID> {

    boolean existsByUserIdAndGroupId(UUID userId, UUID groupId);

    Optional<MembershipEntity> findByUserIdAndGroupId(UUID userId, UUID groupId);

    List<MembershipEntity> findByGroupId(UUID groupId);

    List<MembershipEntity> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
