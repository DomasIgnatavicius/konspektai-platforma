package lt.vgtu.konspektai.notes.dto;

import java.time.Instant;
import java.util.UUID;

public record NoteRowResponse(UUID id, String title, String status, String statusLabel, boolean mine, String authorName,
                              Instant updatedAt) {
}
