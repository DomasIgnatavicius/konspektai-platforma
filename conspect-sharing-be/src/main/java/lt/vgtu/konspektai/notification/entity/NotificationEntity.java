package lt.vgtu.konspektai.notification.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification")
@Getter
@Setter
@NoArgsConstructor
public class NotificationEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID userId;
    private String message;
    private String link;
    private Instant createdAt;
    private Instant readAt;
}
