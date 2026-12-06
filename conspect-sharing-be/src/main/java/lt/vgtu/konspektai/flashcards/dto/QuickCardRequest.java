package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

public record QuickCardRequest(UUID setId, String newSetTitle, UUID sourceNoteId, String question, String answer) {
}
