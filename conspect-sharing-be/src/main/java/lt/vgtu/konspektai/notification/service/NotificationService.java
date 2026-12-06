package lt.vgtu.konspektai.notification.service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notification.domain.NotificationView;
import lt.vgtu.konspektai.notification.entity.NotificationEntity;
import lt.vgtu.konspektai.notification.entity.NotificationEntityMapper;
import lt.vgtu.konspektai.notification.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notifications;
    private final NotificationEntityMapper mapper;
    private final EmailGateway emailGateway;
    private final Clock clock;

    @Transactional
    public UUID notify(UUID userId, String message, String link) {
        NotificationEntity n = new NotificationEntity();
        n.setUserId(userId);
        n.setMessage(message);
        n.setLink(link);
        n.setCreatedAt(clock.instant());
        return notifications.save(n).getId();
    }

    @Transactional
    public String sendEmail(String to, String subject, String body, String link, String idempotencyKey) {
        return emailGateway.send(to, subject, body, link, idempotencyKey);
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return notifications.countByUserIdAndReadAtIsNull(userId);
    }

    @Transactional(readOnly = true)
    public List<NotificationView> list(UUID userId) {
        return mapper.toViews(notifications.findTop100ByUserIdOrderByCreatedAtDesc(userId));
    }

    @Transactional
    public void markAllRead(UUID userId) {
        notifications.findByUserIdAndReadAtIsNull(userId).forEach(n -> n.setReadAt(clock.instant()));
    }
}
