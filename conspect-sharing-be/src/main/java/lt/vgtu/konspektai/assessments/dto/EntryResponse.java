package lt.vgtu.konspektai.assessments.dto;

import java.time.Instant;
import java.util.UUID;

/** {@code due} – suformatuota data vartotojo laiko juostoje, {@code date} – diena (ISO). */
public record EntryResponse(UUID id, String title, Instant dueAt, String due, String date, String subjectName,
                            String groupName, boolean group, boolean cancelled, boolean mine, String statusLabel) {
}
