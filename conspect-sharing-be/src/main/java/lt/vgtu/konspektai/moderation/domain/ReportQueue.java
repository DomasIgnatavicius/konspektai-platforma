package lt.vgtu.konspektai.moderation.domain;

import java.util.List;

/** Laukiantys ir neseniai išnagrinėti pranešimai. */
public record ReportQueue(List<ReportDetails> pending, List<ReportDetails> resolved) {
}
