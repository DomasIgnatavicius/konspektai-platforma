package lt.vgtu.konspektai.material.domain;

import java.time.Instant;
import java.util.UUID;

/** Komentaras peržiūrinčio vartotojo požiūriu. */
public record CommentView(UUID id, String authorName, String body, Instant createdAt, boolean mine, boolean edited) {
}
