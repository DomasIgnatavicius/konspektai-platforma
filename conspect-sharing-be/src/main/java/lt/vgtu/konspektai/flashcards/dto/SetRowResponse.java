package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

public record SetRowResponse(UUID id, String title, String status, String statusLabel, long cardCount) {
}
