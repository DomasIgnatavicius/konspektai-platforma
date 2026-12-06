package lt.vgtu.konspektai.assessments.service;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.account.domain.UserSummary;
import lt.vgtu.konspektai.account.service.AccountService;
import lt.vgtu.konspektai.assessments.domain.Assessment;
import lt.vgtu.konspektai.assessments.domain.ReminderChannel;
import lt.vgtu.konspektai.assessments.domain.ReminderStatus;
import lt.vgtu.konspektai.assessments.entity.AssessmentEntity;
import lt.vgtu.konspektai.assessments.entity.ReminderEntity;
import lt.vgtu.konspektai.assessments.entity.ReminderPreferenceEntity;
import lt.vgtu.konspektai.assessments.repository.AssessmentRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderOverrideRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderPreferenceRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderRepository;
import lt.vgtu.konspektai.catalog.service.CatalogService;
import lt.vgtu.konspektai.notification.service.NotificationService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Priminimų siuntimas (PA14, 12FR, 7NFR). Kiekvienam gavėjui, kurio priminimo laikas atėjo,
 * sukuriama užduotis su unikaliu deduplikavimo raktu – duomenų bazės apribojimas neleidžia
 * to paties priminimo suplanuoti du kartus. Laikinos klaidos kartojamos, nuolatinės – „FAILED“.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderDispatcher {

    private static final int MAX_ATTEMPTS = 3;

    private static final Duration LOOKAHEAD = Duration.ofMinutes(AssessmentService.MAX_REMINDER_MINUTES);
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AssessmentRepository assessments;
    private final ReminderPreferenceRepository preferences;
    private final ReminderOverrideRepository overrides;
    private final ReminderRepository reminders;
    private final CatalogService catalogService;
    private final AccountService accountService;
    private final NotificationService notificationService;
    private final TransactionTemplate transactionTemplate;

    /** @return išsiųstų priminimų skaičius */
    public synchronized int dispatch(Instant now) {
        plan(now);
        int sent = 0;
        for (ReminderEntity reminder : reminders.findByStatusOrderByScheduledForAsc(ReminderStatus.PENDING)) {
            if (deliver(reminder.getId(), now)) {
                sent++;
            }
        }
        return sent;
    }

    private void plan(Instant now) {
        List<AssessmentEntity> upcoming = assessments.findByStatusAndDueAtBetween(Assessment.Status.SCHEDULED, now, now.plus(LOOKAHEAD));
        for (AssessmentEntity a : upcoming) {
            List<UUID> recipients = a.getVisibility() == Assessment.Visibility.GROUP ? catalogService.memberIds(a.getGroupId()) : List.of(a.getAuthorId());
            for (UUID userId : recipients) {
                Settings s = effective(userId, a.getId());
                if (!s.enabled()) {
                    continue;
                }
                Instant sendAt = a.getDueAt().minus(Duration.ofMinutes(s.minutesBefore()));
                if (now.isBefore(sendAt)) {
                    continue;
                }
                for (ReminderChannel channel : s.channels()) {
                    schedule(a, userId, channel, s.minutesBefore(), sendAt);
                }
            }
        }
    }

    private void schedule(AssessmentEntity a, UUID userId, ReminderChannel channel, int minutes, Instant sendAt) {
        String key = userId + ":" + a.getId() + ":v" + a.getVersion() + ":" + channel + ":" + minutes;
        if (reminders.existsByDedupKey(key)) {
            return;
        }
        ReminderEntity r = new ReminderEntity();
        r.setUserId(userId);
        r.setAssessmentId(a.getId());
        r.setAssessmentVersion(a.getVersion());
        r.setChannel(channel);
        r.setMinutesBefore(minutes);
        r.setScheduledFor(sendAt);
        r.setStatus(ReminderStatus.PENDING);
        r.setDedupKey(key);
        try {
            transactionTemplate.executeWithoutResult(tx -> reminders.saveAndFlush(r));
        } catch (DataIntegrityViolationException duplicate) {
            log.debug("Priminimas {} jau suplanuotas", key);
        }
    }

    private boolean deliver(UUID reminderId, Instant now) {
        Boolean result = transactionTemplate.execute(tx -> {
            ReminderEntity r = reminders.findById(reminderId).orElse(null);
            if (r == null || r.getStatus() != ReminderStatus.PENDING) {
                return false;
            }
            AssessmentEntity a = assessments.findById(r.getAssessmentId()).orElse(null);
            // Datai ar nustatymams pasikeitus nebeišsiųsta užduotis atšaukiama.
            if (a == null || a.getStatus() != Assessment.Status.SCHEDULED || a.getVersion() != r.getAssessmentVersion()
                    || !a.getDueAt().isAfter(now) || !stillWanted(r, a)) {
                r.setStatus(ReminderStatus.CANCELLED);
                return false;
            }
            UserSummary user = accountService.findById(r.getUserId()).filter(UserSummary::active).orElse(null);
            if (user == null) {
                r.setStatus(ReminderStatus.CANCELLED);
                return false;
            }
            try {
                String when = FORMAT.format(a.getDueAt().atZone(zone(user.timezone())));
                String text = "Primename: „" + a.getTitle() + "“ – " + when + ".";
                String link = "/calendar/" + a.getId();
                if (r.getChannel() == ReminderChannel.PLATFORM) {
                    r.setProviderId(notificationService.notify(r.getUserId(), text, link).toString());
                } else {
                    r.setProviderId(notificationService.sendEmail(user.email(), "Artėja atsiskaitymas: " + a.getTitle(),
                            text, link, r.getDedupKey()));
                }
                r.setStatus(ReminderStatus.SENT);
                r.setSentAt(now);
                return true;
            } catch (RuntimeException e) {
                r.setAttempts(r.getAttempts() + 1);
                r.setLastError(e.getClass().getSimpleName());
                if (r.getAttempts() >= MAX_ATTEMPTS) {
                    r.setStatus(ReminderStatus.FAILED);
                }
                log.warn("Nepavyko išsiųsti priminimo {}: {}", r.getId(), e.getMessage());
                return false;
            }
        });
        return Boolean.TRUE.equals(result);
    }

    private boolean stillWanted(ReminderEntity r, AssessmentEntity a) {
        Settings s = effective(r.getUserId(), a.getId());
        return s.enabled() && s.minutesBefore() == r.getMinutesBefore() && s.channels().contains(r.getChannel())
                && (a.getVisibility() != Assessment.Visibility.GROUP || catalogService.isMember(r.getUserId(), a.getGroupId()));
    }

    private Settings effective(UUID userId, UUID assessmentId) {
        return overrides.findByUserIdAndAssessmentId(userId, assessmentId)
                .map(o -> Settings.of(o.isEnabled(), o.getMinutesBefore(), o.isEmailChannel(), o.isPlatformChannel()))
                .orElseGet(() -> {
                    ReminderPreferenceEntity p = preferences.findById(userId).orElseGet(() -> ReminderPreferenceEntity.defaults(userId));
                    return Settings.of(p.isEnabled(), p.getMinutesBefore(), p.isEmailChannel(), p.isPlatformChannel());
                });
    }

    private static ZoneId zone(String id) {
        try {
            return ZoneId.of(id);
        } catch (Exception e) {
            return ZoneId.of("Europe/Vilnius");
        }
    }

    private record Settings(boolean enabled, int minutesBefore, List<ReminderChannel> channels) {
        static Settings of(boolean enabled, int minutes, boolean email, boolean platform) {
            List<ReminderChannel> channels = new ArrayList<>();
            if (platform) {
                channels.add(ReminderChannel.PLATFORM);
            }
            if (email) {
                channels.add(ReminderChannel.EMAIL);
            }
            return new Settings(enabled, minutes, channels);
        }
    }
}
