package lt.vgtu.konspektai.notes.domain;

import java.util.UUID;

public record CoAuthor(UUID userId, String name, String email, boolean active) {
}
