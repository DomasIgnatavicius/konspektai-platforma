package lt.vgtu.konspektai.flashcards.dto;

import java.util.List;
import java.util.UUID;

public record SetBodyResponse(MaterialResponse material, List<FlashcardResponse> cards, UUID sourceNoteId,
                              String sourceTitle) {
}
