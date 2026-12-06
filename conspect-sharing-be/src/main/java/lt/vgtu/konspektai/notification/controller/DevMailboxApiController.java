package lt.vgtu.konspektai.notification.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notification.dto.EmailResponse;
import lt.vgtu.konspektai.notification.dto.NotificationDtoMapper;
import lt.vgtu.konspektai.notification.service.DevMailboxService;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Kūrimo aplinkos pašto dėžutė – išsiųsti laiškai (patvirtinimo, atkūrimo, priminimų).
 * Įjungiama savybe {@code app.dev-mailbox=true}; gamybinėje aplinkoje išjungiama.
 */
@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.dev-mailbox", havingValue = "true")
public class DevMailboxApiController {

    private final DevMailboxService mailbox;
    private final NotificationDtoMapper mapper;

    @GetMapping("/api/dev/mailbox")
    public List<EmailResponse> mailbox(@RequestParam(required = false) String to) {
        return mapper.toEmailResponses(mailbox.mailbox(to));
    }
}
