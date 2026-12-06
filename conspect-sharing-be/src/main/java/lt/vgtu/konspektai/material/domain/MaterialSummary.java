package lt.vgtu.konspektai.material.domain;

import java.time.Instant;
import java.util.UUID;

public record MaterialSummary(
        UUID id,
        UUID authorId,
        MaterialForm form,
        MaterialStatus status,
        String title,
        String description,
        UUID topicId,
        UUID typeId,
        Instant publishedAt,
        Instant updatedAt) {

    public boolean published() {
        return status == MaterialStatus.PUBLISHED;
    }
}
