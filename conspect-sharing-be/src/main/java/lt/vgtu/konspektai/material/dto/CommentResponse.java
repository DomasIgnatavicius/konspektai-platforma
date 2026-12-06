package lt.vgtu.konspektai.material.dto;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(UUID id, String authorName, String body, Instant createdAt, boolean mine, boolean edited) {
}
