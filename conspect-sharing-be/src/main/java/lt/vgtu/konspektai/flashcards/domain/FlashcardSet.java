package lt.vgtu.konspektai.flashcards.domain;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.catalog.domain.TopicPath;
import lt.vgtu.konspektai.material.domain.MaterialSummary;

/** Kortelių rinkinys su kortelėmis, šaltinio konspektu ir klasifikacija. */
public record FlashcardSet(MaterialSummary material, List<Flashcard> cards, UUID sourceNoteId, String sourceTitle,
                           TopicPath path) {
}
