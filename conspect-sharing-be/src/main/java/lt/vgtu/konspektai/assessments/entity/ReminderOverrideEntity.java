package lt.vgtu.konspektai.assessments.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Gavėjo priminimo nustatymas konkrečiam atsiskaitymui (Priminimo_nustatymas). */
@Entity
@Table(name = "reminder_override")
@Getter
@Setter
@NoArgsConstructor
public class ReminderOverrideEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID userId;
    private UUID assessmentId;
    private boolean enabled;
    private int minutesBefore;
    private boolean emailChannel;
    private boolean platformChannel;
}
