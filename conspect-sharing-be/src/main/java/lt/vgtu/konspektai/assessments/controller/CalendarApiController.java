package lt.vgtu.konspektai.assessments.controller;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.assessments.dto.AssessmentDetailResponse;
import lt.vgtu.konspektai.assessments.dto.AssessmentDtoMapper;
import lt.vgtu.konspektai.assessments.dto.AssessmentRequest;
import lt.vgtu.konspektai.assessments.dto.CalendarResponse;
import lt.vgtu.konspektai.assessments.dto.CreatedResponse;
import lt.vgtu.konspektai.assessments.dto.ReminderRequest;
import lt.vgtu.konspektai.assessments.service.AssessmentService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Atsiskaitymų kalendorius ir priminimų nustatymai (PA12, PA13). */
@RestController
@RequestMapping("/api/calendar")
@RequiredArgsConstructor
public class CalendarApiController {

    private final AssessmentService service;
    private final AssessmentDtoMapper mapper;

    @GetMapping
    public CalendarResponse calendar(@AuthenticationPrincipal UserPrincipal me, @RequestParam(required = false) String month) {
        return mapper.toResponse(service.calendarMonth(me, parseMonth(month)));
    }

    @PostMapping
    public CreatedResponse create(@AuthenticationPrincipal UserPrincipal me, @RequestBody AssessmentRequest body) {
        return new CreatedResponse(service.create(me, mapper.toInput(body)), "Atsiskaitymas išsaugotas.");
    }

    @GetMapping("/{id}")
    public AssessmentDetailResponse detail(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        return mapper.toResponse(service.detail(id, me));
    }

    @PutMapping("/{id}")
    public MessageResponse update(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                  @RequestBody AssessmentRequest body) {
        service.update(id, me, mapper.toInput(body));
        return new MessageResponse("Atsiskaitymas atnaujintas.");
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        service.cancel(id, me);
        return new MessageResponse("Atsiskaitymas pašalintas.");
    }

    @PutMapping("/{id}/reminder")
    public MessageResponse reminder(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                    @RequestBody ReminderRequest body) {
        service.saveOverride(id, me, mapper.toSettings(body));
        return new MessageResponse("Priminimo nustatymai išsaugoti.");
    }

    @DeleteMapping("/{id}/reminder")
    public MessageResponse resetReminder(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        service.clearOverride(id, me.id());
        return new MessageResponse("Taikomi numatytieji priminimo nustatymai.");
    }

    @GetMapping("/settings")
    public ReminderRequest settings(@AuthenticationPrincipal UserPrincipal me) {
        return mapper.toRequest(service.preference(me.id()));
    }

    @PutMapping("/settings")
    public MessageResponse saveSettings(@AuthenticationPrincipal UserPrincipal me, @RequestBody ReminderRequest body) {
        service.savePreference(me.id(), mapper.toSettings(body));
        return new MessageResponse("Priminimų nustatymai išsaugoti.");
    }

    private static YearMonth parseMonth(String value) {
        try {
            return value == null || value.isBlank() ? null : YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
