package lt.vgtu.konspektai.notification.domain;

import java.time.Instant;
import java.util.UUID;

/** Laiškas, priimtas pranešimų siuntimo paslaugos. */
public record OutboundEmail(UUID id, String recipient, String subject, String body, String link, String idempotencyKey,
                            Instant createdAt) {
}
