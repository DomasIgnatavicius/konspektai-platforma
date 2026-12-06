package lt.vgtu.konspektai.notification.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.notification.entity.NotificationEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {

    long countByUserIdAndReadAtIsNull(UUID userId);

    List<NotificationEntity> findTop100ByUserIdOrderByCreatedAtDesc(UUID userId);

    List<NotificationEntity> findByUserIdAndReadAtIsNull(UUID userId);

    List<NotificationEntity> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
