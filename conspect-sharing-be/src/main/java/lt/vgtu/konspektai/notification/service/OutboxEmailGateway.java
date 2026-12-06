package lt.vgtu.konspektai.notification.service;

import java.time.Clock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.notification.entity.OutboundEmailEntity;
import lt.vgtu.konspektai.notification.repository.OutboundEmailRepository;

import org.springframework.stereotype.Component;

/**
 * Numatytasis adapteris: laiškai įrašomi į siuntimo dėžutę (outbound_email), kurią galima
 * peržiūrėti kūrimo aplinkoje {@code /dev/mailbox}. Gamybinėje aplinkoje čia jungiamas SMTP
 * ar kitos paslaugos klientas su tuo pačiu idempotentiškumo raktu.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxEmailGateway implements EmailGateway {

    private final OutboundEmailRepository repository;
    private final Clock clock;

    @Override
    public String send(String to, String subject, String body, String link, String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey)
                .map(existing -> existing.getId().toString())
                .orElseGet(() -> {
                    OutboundEmailEntity email = new OutboundEmailEntity();
                    email.setRecipient(to);
                    email.setSubject(subject);
                    email.setBody(body);
                    email.setLink(link);
                    email.setIdempotencyKey(idempotencyKey);
                    email.setCreatedAt(clock.instant());
                    repository.save(email);
                    log.info("El. laiškas priimtas siuntimui: {} -> {}", subject, to);
                    return email.getId().toString();
                });
    }
}
