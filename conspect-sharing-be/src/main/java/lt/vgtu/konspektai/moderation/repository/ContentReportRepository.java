package lt.vgtu.konspektai.moderation.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.moderation.domain.ReportStatus;
import lt.vgtu.konspektai.moderation.entity.ContentReportEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentReportRepository extends JpaRepository<ContentReportEntity, UUID> {

    List<ContentReportEntity> findByStatusOrderByCreatedAtAsc(ReportStatus status);

    List<ContentReportEntity> findTop50ByStatusOrderByReviewedAtDesc(ReportStatus status);

    List<ContentReportEntity> findByReporterId(UUID reporterId);
}
