package lt.vgtu.konspektai.material.domain;

import java.util.UUID;

public record CommentSummary(UUID id, UUID materialId, UUID authorId, String body, boolean visible) {
}
