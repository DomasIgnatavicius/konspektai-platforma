package lt.vgtu.konspektai.moderation.domain;

/** Administratoriaus sprendimas dėl pranešimo. */
public enum ReportDecision {
    KEEP("Palikti"),
    REMOVE("Pašalinti"),
    FORWARD("Perduoti autoriui");

    private final String label;

    ReportDecision(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
