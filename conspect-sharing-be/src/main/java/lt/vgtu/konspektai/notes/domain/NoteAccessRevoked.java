package lt.vgtu.konspektai.notes.domain;

import java.util.UUID;

/** Įvykis: bendraautorio teisė atšaukta – jo redagavimo kanalas uždaromas. */
public record NoteAccessRevoked(UUID noteId, UUID userId) {
}
