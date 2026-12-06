package lt.vgtu.konspektai.assessments.domain;

import java.time.LocalDateTime;
import java.util.UUID;

/** Atsiskaitymo kūrimo / keitimo duomenys (data – vartotojo laiko juostoje). */
public record AssessmentInput(String title, UUID subjectId, LocalDateTime dueAt, boolean group, UUID groupId) {
}
