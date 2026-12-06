package lt.vgtu.konspektai.notes.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Konspekto turinys; pirminis raktas sutampa su medžiagos įrašo raktu. */
@Entity
@Table(name = "note")
@Getter
@Setter
@NoArgsConstructor
public class NoteEntity {

    @Id
    private UUID materialId;
    private String content;
    private long revision;
    private Instant updatedAt;
    private UUID updatedBy;
}
