package lt.vgtu.konspektai.notes.dto;

import java.time.Instant;
import java.util.UUID;

/** Konspekto medžiagos įrašas redaktoriui. */
public record MaterialResponse(UUID id, UUID authorId, String form, String status, String title, String description,
                               UUID topicId, UUID typeId, Instant publishedAt, Instant updatedAt) {
}
