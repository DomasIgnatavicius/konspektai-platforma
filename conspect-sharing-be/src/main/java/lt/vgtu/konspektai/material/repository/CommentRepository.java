package lt.vgtu.konspektai.material.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.material.domain.CommentStatus;
import lt.vgtu.konspektai.material.entity.CommentEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<CommentEntity, UUID> {

    List<CommentEntity> findByMaterialIdAndStatusOrderByCreatedAtAsc(UUID materialId, CommentStatus status);

    List<CommentEntity> findByAuthorId(UUID authorId);
}
