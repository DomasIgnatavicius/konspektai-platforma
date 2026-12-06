package lt.vgtu.konspektai.assessments.domain;

/** Atsiskaitymui taikomi priminimo nustatymai; {@code override} – ar jie individualūs. */
public record EffectiveReminder(boolean enabled, int minutesBefore, boolean email, boolean platform, boolean override) {
}
