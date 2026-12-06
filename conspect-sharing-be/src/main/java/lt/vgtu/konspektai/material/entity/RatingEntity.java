package lt.vgtu.konspektai.material.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rating")
@Getter
@Setter
@NoArgsConstructor
public class RatingEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID materialId;
    private UUID userId;
    private int score;
    private Instant updatedAt;
}
