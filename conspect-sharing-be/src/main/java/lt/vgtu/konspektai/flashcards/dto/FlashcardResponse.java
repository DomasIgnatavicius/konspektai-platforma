package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

public record FlashcardResponse(UUID id, String question, String answer, int sortOrder) {
}
