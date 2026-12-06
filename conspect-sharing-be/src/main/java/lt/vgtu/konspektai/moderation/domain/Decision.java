package lt.vgtu.konspektai.moderation.domain;

/** Sprendimas, jo priežastis ir (pašalinimo atveju) aiškus patvirtinimas. */
public record Decision(ReportDecision decision, String reason, boolean confirmRemoval) {
}
