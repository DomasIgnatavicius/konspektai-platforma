package lt.vgtu.konspektai.notification.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notification.dto.NotificationDtoMapper;
import lt.vgtu.konspektai.notification.dto.NotificationResponse;
import lt.vgtu.konspektai.notification.dto.UnreadCountResponse;
import lt.vgtu.konspektai.notification.service.NotificationService;
import lt.vgtu.konspektai.shared.UserPrincipal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Pranešimai platformoje. */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationApiController {

    private final NotificationService notificationService;
    private final NotificationDtoMapper mapper;

    @GetMapping
    public List<NotificationResponse> list(@AuthenticationPrincipal UserPrincipal me) {
        return mapper.toResponses(notificationService.list(me.id()));
    }

    @GetMapping("/unread")
    public UnreadCountResponse unread(@AuthenticationPrincipal UserPrincipal me) {
        return new UnreadCountResponse(notificationService.unreadCount(me.id()));
    }

    @PostMapping("/read")
    public ResponseEntity<Void> markRead(@AuthenticationPrincipal UserPrincipal me) {
        notificationService.markAllRead(me.id());
        return ResponseEntity.noContent().build();
    }
}
