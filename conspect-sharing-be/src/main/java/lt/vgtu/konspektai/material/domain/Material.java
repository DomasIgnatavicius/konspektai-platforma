package lt.vgtu.konspektai.material.domain;

import java.time.Instant;
import java.util.UUID;


/** Mokymosi medžiaga: bendras įrašas visoms turinio formoms. */
public record Material(UUID id, UUID authorId, UUID topicId, UUID typeId, String title, String description,
                       MaterialForm form, MaterialStatus status, int version, Instant publishedAt, boolean rightsConfirmed,
                       long downloadCount, double ratingAvg, int ratingCount, Instant createdAt, Instant updatedAt) {
}
