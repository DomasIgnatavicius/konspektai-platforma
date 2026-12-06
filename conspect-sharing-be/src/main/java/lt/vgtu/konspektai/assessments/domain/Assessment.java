package lt.vgtu.konspektai.assessments.domain;

import java.time.Instant;
import java.util.UUID;

/** Atsiskaitymas (asmeninis arba grupės). */
public record Assessment(UUID id, UUID authorId, UUID subjectId, UUID groupId, String title, Instant dueAt,
                         Visibility visibility, Status status, int version, Instant createdAt) {

    public enum Visibility { PERSONAL, GROUP }

    public enum Status { SCHEDULED, CANCELLED }

    public boolean isGroup() {
        return visibility == Visibility.GROUP;
    }

    public boolean isCancelled() {
        return status == Status.CANCELLED;
    }

    /** Atsiskaitymo būsena vartotojui: „Suplanuotas“, „Įvykęs“ arba „Atšauktas“. */
    public String statusLabel(Instant now) {
        if (isCancelled()) {
            return "Atšauktas";
        }
        return dueAt.isBefore(now) ? "Įvykęs" : "Suplanuotas";
    }
}
