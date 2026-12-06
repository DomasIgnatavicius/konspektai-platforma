package lt.vgtu.konspektai.assessments.dto;

public record ReminderResponse(boolean enabled, int minutesBefore, boolean email, boolean platform, boolean override) {
}
