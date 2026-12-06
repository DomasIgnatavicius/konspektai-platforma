package lt.vgtu.konspektai.notes.entity;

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
import lt.vgtu.konspektai.notes.domain.CoAuthorStatus;

/** Bendraautorystė – redagavimo teisė konkrečiam konspektui (ne paskyros rolė). */
@Entity
@Table(name = "co_authorship")
@Getter
@Setter
@NoArgsConstructor
public class CoAuthorshipEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID noteId;
    private UUID userId;
    @Enumerated(EnumType.STRING)
    private CoAuthorStatus status;
    private Instant invitedAt;
}
