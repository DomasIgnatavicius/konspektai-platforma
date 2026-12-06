package lt.vgtu.konspektai.notification.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.notification.domain.OutboundEmail;
import lt.vgtu.konspektai.notification.entity.NotificationEntityMapper;
import lt.vgtu.konspektai.notification.repository.OutboundEmailRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Kūrimo aplinkos pašto dėžutė: siuntimo dėžutės (outbound_email) peržiūra. */
@Service
@RequiredArgsConstructor
public class DevMailboxService {

    private final OutboundEmailRepository repository;
    private final NotificationEntityMapper mapper;

    @Transactional(readOnly = true)
    public List<OutboundEmail> mailbox(String recipient) {
        return mapper.toEmails(recipient == null || recipient.isBlank()
                ? repository.findTop200ByOrderByCreatedAtDesc()
                : repository.findByRecipientOrderByCreatedAtDesc(recipient.trim().toLowerCase()));
    }
}
