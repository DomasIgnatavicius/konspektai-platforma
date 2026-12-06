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
import lt.vgtu.konspektai.material.domain.MaterialForm;
import lt.vgtu.konspektai.material.domain.MaterialStatus;

@Entity
@Table(name = "material")
@Getter
@Setter
@NoArgsConstructor
public class MaterialEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID authorId;
    private UUID topicId;
    private UUID typeId;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private MaterialForm form;

    @Enumerated(EnumType.STRING)
    private MaterialStatus status;

    private int version;
    private Instant publishedAt;
    private boolean rightsConfirmed;
    private long downloadCount;
    private double ratingAvg;
    private int ratingCount;
    private Instant createdAt;
    private Instant updatedAt;
}
