package lt.vgtu.konspektai.assessments.service;

import java.time.Clock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Periodiškai (kas minutę) tikrina artėjančius atsiskaitymus – priminimas vėluoja ne daugiau 5 min. */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.reminders.enabled", havingValue = "true", matchIfMissing = true)
public class ReminderScheduler {

    private final ReminderDispatcher dispatcher;
    private final Clock clock;

    @Scheduled(fixedDelayString = "${app.reminders.interval-ms:60000}", initialDelay = 10_000)
    void run() {
        int sent = dispatcher.dispatch(clock.instant());
        if (sent > 0) {
            log.info("Išsiųsta priminimų: {}", sent);
        }
    }
}
