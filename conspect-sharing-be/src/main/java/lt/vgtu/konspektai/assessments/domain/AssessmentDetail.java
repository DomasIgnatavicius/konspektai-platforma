package lt.vgtu.konspektai.assessments.domain;

import java.util.List;

import lt.vgtu.konspektai.catalog.domain.CatalogItem;

/** Atsiskaitymo peržiūra su taikomais priminimo nustatymais ir formos pasirinkimais. */
public record AssessmentDetail(Assessment assessment, String subjectName, String groupName, String authorName,
                               boolean canEdit, String statusLabel, EffectiveReminder reminder,
                               List<CatalogItem> groups, List<CatalogItem> subjects) {
}
