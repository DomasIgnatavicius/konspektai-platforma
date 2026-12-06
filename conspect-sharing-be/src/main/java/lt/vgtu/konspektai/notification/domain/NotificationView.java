package lt.vgtu.konspektai.notification.domain;

import java.time.Instant;
import java.util.UUID;

public record NotificationView(UUID id, String message, String link, Instant createdAt, boolean read) {
}
