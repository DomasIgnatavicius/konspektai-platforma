package lt.vgtu.konspektai.assessments.dto;

import java.util.List;

public record DayResponse(String date, int dayOfMonth, boolean inMonth, boolean today, List<EntryResponse> entries) {
}
