package lt.vgtu.konspektai.assessments.domain;

/** Atsiskaitymas kalendoriuje konkretaus vartotojo požiūriu. */
public record CalendarEntry(Assessment assessment, String subjectName, String groupName, boolean mine, String statusLabel) {
}
