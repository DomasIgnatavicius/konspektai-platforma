package lt.vgtu.konspektai.assessments.dto;

import java.time.Instant;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.shared.TimeFormatter;

import org.mapstruct.Named;
import org.springframework.stereotype.Component;

/** Atsiskaitymo laiko formatai atsakymams (prisijungusio vartotojo laiko juostoje), naudojami MapStruct. */
@Component
@RequiredArgsConstructor
public class DueFormats {

    private final TimeFormatter fmt;

    @Named("dateTime")
    public String dateTime(Instant instant) {
        return fmt.dt(instant);
    }

    @Named("date")
    public String date(Instant instant) {
        return fmt.date(instant);
    }

    @Named("input")
    public String input(Instant instant) {
        return fmt.input(instant);
    }
}
