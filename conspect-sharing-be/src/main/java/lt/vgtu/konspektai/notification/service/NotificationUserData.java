package lt.vgtu.konspektai.notification.service;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notification.repository.NotificationRepository;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(50)
@RequiredArgsConstructor
public class NotificationUserData implements UserDataContributor {

    private final NotificationRepository repository;

    @Override
    public String section() {
        return "notifications";
    }

    @Override
    public Object export(UUID userId) {
        return repository.findByUserId(userId).stream()
                .map(n -> new Exported(n.getMessage(), n.getLink(), n.getCreatedAt().toString()))
                .toList();
    }

    @Override
    public void erase(UUID userId) {
        repository.deleteByUserId(userId);
    }

    record Exported(String message, String link, String createdAt) {
    }
}
