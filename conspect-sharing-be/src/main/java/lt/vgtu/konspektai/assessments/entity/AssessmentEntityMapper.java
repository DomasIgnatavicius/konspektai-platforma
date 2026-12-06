package lt.vgtu.konspektai.assessments.entity;

import lt.vgtu.konspektai.assessments.domain.Assessment;
import lt.vgtu.konspektai.assessments.domain.EffectiveReminder;
import lt.vgtu.konspektai.assessments.domain.ReminderSettings;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/** Atsiskaitymų ir priminimų nustatymų esybės ↔ domeno modeliai. */
@Mapper
public interface AssessmentEntityMapper {

    Assessment toDomain(AssessmentEntity entity);

    @Mapping(target = "email", source = "emailChannel")
    @Mapping(target = "platform", source = "platformChannel")
    ReminderSettings toSettings(ReminderPreferenceEntity entity);

    @Mapping(target = "email", source = "emailChannel")
    @Mapping(target = "platform", source = "platformChannel")
    @Mapping(target = "override", constant = "true")
    EffectiveReminder toEffective(ReminderOverrideEntity entity);

    EffectiveReminder toEffective(ReminderSettings settings, boolean override);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "emailChannel", source = "email")
    @Mapping(target = "platformChannel", source = "platform")
    void update(@MappingTarget ReminderPreferenceEntity entity, ReminderSettings settings);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "assessmentId", ignore = true)
    @Mapping(target = "emailChannel", source = "email")
    @Mapping(target = "platformChannel", source = "platform")
    void update(@MappingTarget ReminderOverrideEntity entity, ReminderSettings settings);
}
