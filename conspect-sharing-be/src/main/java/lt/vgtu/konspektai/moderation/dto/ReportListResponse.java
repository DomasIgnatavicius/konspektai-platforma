package lt.vgtu.konspektai.moderation.dto;

import java.util.List;

public record ReportListResponse(List<ReportResponse> pending, List<ReportResponse> resolved) {
}
