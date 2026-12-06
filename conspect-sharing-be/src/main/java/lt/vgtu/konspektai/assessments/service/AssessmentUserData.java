package lt.vgtu.konspektai.assessments.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.assessments.domain.Assessment;
import lt.vgtu.konspektai.assessments.repository.AssessmentRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderOverrideRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderPreferenceRepository;
import lt.vgtu.konspektai.assessments.repository.ReminderRepository;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
@RequiredArgsConstructor
public class AssessmentUserData implements UserDataContributor {

    private final AssessmentRepository assessments;
    private final ReminderPreferenceRepository preferences;
    private final ReminderOverrideRepository overrides;
    private final ReminderRepository reminders;

    @Override
    public String section() {
        return "assessments";
    }

    @Override
    public Object export(UUID userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("entered", assessments.findByAuthorId(userId).stream()
                .map(a -> Map.of("title", a.getTitle(), "dueAt", a.getDueAt().toString(),
                        "visibility", a.getVisibility().name(), "status", a.getStatus().name()))
                .toList());
        preferences.findById(userId).ifPresent(p -> data.put("reminderPreference", Map.of(
                "enabled", p.isEnabled(), "minutesBefore", p.getMinutesBefore(),
                "email", p.isEmailChannel(), "platform", p.isPlatformChannel())));
        data.put("remindersSent", reminders.findByUserId(userId).size());
        return data;
    }

    @Override
    public void erase(UUID userId) {
        reminders.deleteByUserId(userId);
        overrides.deleteByUserId(userId);
        preferences.findById(userId).ifPresent(preferences::delete);
        // Asmeniniai atsiskaitymai – privatūs; grupės atsiskaitymai lieka grupei (autorius anonimizuojamas).
        assessments.findByAuthorIdAndVisibility(userId, Assessment.Visibility.PERSONAL).forEach(a -> {
            overrides.deleteByAssessmentId(a.getId());
            reminders.findAll().stream().filter(r -> r.getAssessmentId().equals(a.getId())).forEach(reminders::delete);
            assessments.delete(a);
        });
    }
}
