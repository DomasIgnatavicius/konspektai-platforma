package lt.vgtu.konspektai.flashcards.domain;

import java.util.UUID;

public record Flashcard(UUID id, String question, String answer, int sortOrder) {
}
