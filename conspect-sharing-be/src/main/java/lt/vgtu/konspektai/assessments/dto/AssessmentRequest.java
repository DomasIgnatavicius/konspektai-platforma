package lt.vgtu.konspektai.assessments.dto;

import java.util.UUID;

/** {@code dueAt} – {@code datetime-local} reikšmė, {@code scope} – PERSONAL arba GROUP. */
public record AssessmentRequest(String title, UUID subjectId, String dueAt, String scope, UUID groupId) {
}
