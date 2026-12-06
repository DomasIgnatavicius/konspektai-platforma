package lt.vgtu.konspektai.flashcards.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "flashcard")
@Getter
@Setter
@NoArgsConstructor
public class FlashcardEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID setId;
    private String question;
    private String answer;
    private int sortOrder;
}
