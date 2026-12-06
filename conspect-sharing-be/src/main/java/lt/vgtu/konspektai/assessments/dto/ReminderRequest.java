package lt.vgtu.konspektai.assessments.dto;

/** Priminimo nustatymai (užklausa ir numatytųjų nustatymų atsakymas). */
public record ReminderRequest(boolean enabled, int minutesBefore, boolean email, boolean platform) {
}
