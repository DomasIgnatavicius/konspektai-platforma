package lt.vgtu.konspektai.assessments.domain;

/** Priminimo nustatymai: numatytieji vartotojo arba konkretaus atsiskaitymo. */
public record ReminderSettings(boolean enabled, int minutesBefore, boolean email, boolean platform) {

    public static final int DEFAULT_MINUTES = 24 * 60;
}
