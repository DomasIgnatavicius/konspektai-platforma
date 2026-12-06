package lt.vgtu.konspektai.assessments.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AssessmentDetailResponse(UUID id, String title, UUID subjectId, String subjectName, UUID groupId,
                                       String groupName, boolean group, boolean cancelled, Instant dueAt, String due,
                                       String dueInput, String authorName, boolean canEdit, String statusLabel,
                                       ReminderResponse reminder, List<ItemResponse> groups, List<ItemResponse> subjects) {
}
