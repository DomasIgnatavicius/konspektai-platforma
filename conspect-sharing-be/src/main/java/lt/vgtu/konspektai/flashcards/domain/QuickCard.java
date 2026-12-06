package lt.vgtu.konspektai.flashcards.domain;

import java.util.UUID;

/** Kortelė iš konspekto fragmento: į esamą rinkinį ({@code setId}) arba į naują ({@code newSetTitle}). */
public record QuickCard(UUID setId, String newSetTitle, UUID sourceNoteId, String question, String answer) {
}
