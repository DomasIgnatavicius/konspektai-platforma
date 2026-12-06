package lt.vgtu.konspektai.assessments.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lt.vgtu.konspektai.assessments.domain.ReminderSettings;

/** Vartotojo numatytieji priminimų nustatymai (taikomi visiems jo atsiskaitymams). */
@Entity
@Table(name = "reminder_preference")
@Getter
@Setter
@NoArgsConstructor
public class ReminderPreferenceEntity {

    @Id
    private UUID userId;
    private boolean enabled = true;
    private int minutesBefore = ReminderSettings.DEFAULT_MINUTES;
    private boolean emailChannel = true;
    private boolean platformChannel = true;

    public static ReminderPreferenceEntity defaults(UUID userId) {
        ReminderPreferenceEntity p = new ReminderPreferenceEntity();
        p.setUserId(userId);
        return p;
    }
}
