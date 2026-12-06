package lt.vgtu.konspektai.assessments.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

import lt.vgtu.konspektai.assessments.domain.AssessmentDetail;
import lt.vgtu.konspektai.assessments.domain.AssessmentInput;
import lt.vgtu.konspektai.assessments.domain.CalendarEntry;
import lt.vgtu.konspektai.assessments.domain.CalendarMonth;
import lt.vgtu.konspektai.assessments.domain.ReminderSettings;
import lt.vgtu.konspektai.shared.BusinessException;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * API užklausos → domeno modeliai ir domeno modeliai → API atsakymai.
 * Datos atsakymuose formatuojamos prisijungusio vartotojo laiko juostoje.
 */
@Mapper(uses = DueFormats.class, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class AssessmentDtoMapper {

    private static final String[] MONTHS = {"Sausis", "Vasaris", "Kovas", "Balandis", "Gegužė", "Birželis", "Liepa",
            "Rugpjūtis", "Rugsėjis", "Spalis", "Lapkritis", "Gruodis"};

    public AssessmentInput toInput(AssessmentRequest request) {
        LocalDateTime due;
        try {
            due = request.dueAt() == null || request.dueAt().isBlank() ? null : LocalDateTime.parse(request.dueAt().trim());
        } catch (DateTimeParseException e) {
            throw new BusinessException("Neteisinga data.");
        }
        return new AssessmentInput(request.title() == null ? "" : request.title(), request.subjectId(), due,
                "GROUP".equals(request.scope()), request.groupId());
    }

    public abstract ReminderSettings toSettings(ReminderRequest request);

    public abstract ReminderRequest toRequest(ReminderSettings settings);

    @Mapping(target = "id", source = "assessment.id")
    @Mapping(target = "title", source = "assessment.title")
    @Mapping(target = "dueAt", source = "assessment.dueAt")
    @Mapping(target = "due", source = "assessment.dueAt", qualifiedByName = "dateTime")
    @Mapping(target = "date", source = "assessment.dueAt", qualifiedByName = "date")
    @Mapping(target = "group", expression = "java(entry.assessment().isGroup())")
    @Mapping(target = "cancelled", expression = "java(entry.assessment().isCancelled())")
    public abstract EntryResponse toResponse(CalendarEntry entry);

    public abstract List<EntryResponse> toEntryResponses(List<CalendarEntry> entries);

    @Mapping(target = "id", source = "assessment.id")
    @Mapping(target = "title", source = "assessment.title")
    @Mapping(target = "subjectId", source = "assessment.subjectId")
    @Mapping(target = "groupId", source = "assessment.groupId")
    @Mapping(target = "dueAt", source = "assessment.dueAt")
    @Mapping(target = "due", source = "assessment.dueAt", qualifiedByName = "dateTime")
    @Mapping(target = "dueInput", source = "assessment.dueAt", qualifiedByName = "input")
    @Mapping(target = "group", expression = "java(detail.assessment().isGroup())")
    @Mapping(target = "cancelled", expression = "java(detail.assessment().isCancelled())")
    public abstract AssessmentDetailResponse toResponse(AssessmentDetail detail);

    public CalendarResponse toResponse(CalendarMonth calendar) {
        YearMonth month = calendar.month();
        List<EntryResponse> entries = toEntryResponses(calendar.entries());
        List<List<DayResponse>> weeks = calendar.weeks().stream()
                .map(week -> week.stream().map(day -> day(day, calendar, entries)).toList())
                .toList();
        return new CalendarResponse(MONTHS[month.getMonthValue() - 1] + " " + month.getYear(), month.toString(),
                month.minusMonths(1).toString(), month.plusMonths(1).toString(), weeks,
                entries.stream().filter(e -> e.date().startsWith(month.toString())).toList(),
                toItems(calendar.groups()), toItems(calendar.subjects()));
    }

    protected abstract List<ItemResponse> toItems(List<lt.vgtu.konspektai.catalog.domain.CatalogItem> items);

    private static DayResponse day(LocalDate day, CalendarMonth calendar, List<EntryResponse> entries) {
        String iso = day.toString();
        return new DayResponse(iso, day.getDayOfMonth(), YearMonth.from(day).equals(calendar.month()),
                day.equals(calendar.today()), entries.stream().filter(e -> e.date().equals(iso)).toList());
    }
}
