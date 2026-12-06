package lt.vgtu.konspektai.flashcards.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Kortelių rinkinys; pirminis raktas sutampa su medžiagos įrašo raktu. */
@Entity
@Table(name = "flashcard_set")
@Getter
@Setter
@NoArgsConstructor
public class FlashcardSetEntity {

    @Id
    private UUID materialId;
    private UUID sourceNoteId;
}
