package lt.vgtu.konspektai.notes.dto;

import java.util.UUID;

public record CoAuthorResponse(UUID userId, String name, String email, boolean active) {
}
