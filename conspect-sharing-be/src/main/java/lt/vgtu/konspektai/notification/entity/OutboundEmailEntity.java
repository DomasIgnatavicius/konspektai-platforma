package lt.vgtu.konspektai.notification.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Laiškas, priimtas pranešimų siuntimo paslaugos (siuntimo dėžutė). */
@Entity
@Table(name = "outbound_email")
@Getter
@Setter
@NoArgsConstructor
public class OutboundEmailEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private String recipient;
    private String subject;
    private String body;
    private String link;
    private String idempotencyKey;
    private Instant createdAt;
}
