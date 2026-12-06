package lt.vgtu.konspektai.notification.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, String message, String link, Instant createdAt, boolean read) {
}
