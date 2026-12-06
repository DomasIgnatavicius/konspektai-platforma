package lt.vgtu.konspektai.moderation.domain;

/** Pranešimo apie turinį priežastis. */
public enum ReportReason {
    INAPPROPRIATE("Netinkamas turinys"),
    MISLEADING("Klaidinantis turinys"),
    OFF_TOPIC("Su dalyku nesusijęs turinys"),
    COPYRIGHT("Galimas autorių teisių pažeidimas"),
    INACCURATE("Netiksli atsiskaitymo informacija");

    private final String label;

    ReportReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
