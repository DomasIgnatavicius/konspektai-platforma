package lt.vgtu.konspektai.notification.dto;

import java.time.Instant;

public record EmailResponse(String recipient, String subject, String body, String link, Instant createdAt) {
}
