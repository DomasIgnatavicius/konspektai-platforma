package lt.vgtu.konspektai.notes.domain;

import lt.vgtu.konspektai.material.domain.MaterialSummary;

/** Konspektas sąraše: savas arba bendrinamas (su autoriaus vardu). */
public record NoteSummary(MaterialSummary material, boolean mine, String authorName) {
}
