package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

public record CreateRequest(String title, UUID sourceNoteId) {
}
