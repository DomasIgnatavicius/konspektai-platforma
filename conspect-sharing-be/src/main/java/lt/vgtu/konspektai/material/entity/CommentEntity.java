package lt.vgtu.konspektai.material.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lt.vgtu.konspektai.material.domain.CommentStatus;

@Entity
@Table(name = "material_comment")
@Getter
@Setter
@NoArgsConstructor
public class CommentEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID materialId;
    private UUID authorId;
    private String body;
    @Enumerated(EnumType.STRING)
    private CommentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
