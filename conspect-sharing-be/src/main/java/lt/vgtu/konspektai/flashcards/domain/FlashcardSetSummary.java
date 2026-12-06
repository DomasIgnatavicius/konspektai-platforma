package lt.vgtu.konspektai.flashcards.domain;

import lt.vgtu.konspektai.material.domain.MaterialSummary;

public record FlashcardSetSummary(MaterialSummary material, long cardCount) {
}
