package lt.vgtu.konspektai.shared;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

/**
 * Laikas saugomas UTC, o rodomas vartotojo laiko juostoje.
 * Šablonuose naudojama kaip {@code ${@fmt.dt(x)}}.
 */
@Component("fmt")
public class TimeFormatter {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public static ZoneId currentZone() {
        return CurrentUser.find().map(UserPrincipal::zone).orElse(ZoneId.of("Europe/Vilnius"));
    }

    public String dt(Instant instant) {
        return instant == null ? "" : DATE_TIME.format(instant.atZone(currentZone()));
    }

    public String date(Instant instant) {
        return instant == null ? "" : DATE.format(instant.atZone(currentZone()));
    }

    /** Reikšmė {@code datetime-local} laukui. */
    public String input(Instant instant) {
        return instant == null ? "" : INPUT.format(instant.atZone(currentZone()));
    }

    public static Instant parseLocal(LocalDateTime local, ZoneId zone) {
        return local.atZone(zone).toInstant();
    }
}
