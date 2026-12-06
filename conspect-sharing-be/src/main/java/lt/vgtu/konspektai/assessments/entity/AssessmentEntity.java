package lt.vgtu.konspektai.assessments.entity;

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
import lt.vgtu.konspektai.assessments.domain.Assessment;

@Entity
@Table(name = "assessment")
@Getter
@Setter
@NoArgsConstructor
public class AssessmentEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID authorId;
    private UUID subjectId;
    private UUID groupId;
    private String title;
    private Instant dueAt;

    @Enumerated(EnumType.STRING)
    private Assessment.Visibility visibility;

    @Enumerated(EnumType.STRING)
    private Assessment.Status status;

    /** Didinama keičiant datą – sena priminimų užduotis tampa neaktuali. */
    private int version;
    private Instant createdAt;

}
