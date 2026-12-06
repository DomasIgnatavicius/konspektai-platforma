package lt.vgtu.konspektai.assessments.dto;

import java.util.List;

public record CalendarResponse(String monthLabel, String month, String prevMonth, String nextMonth,
                               List<List<DayResponse>> weeks, List<EntryResponse> entries, List<ItemResponse> groups,
                               List<ItemResponse> subjects) {
}
