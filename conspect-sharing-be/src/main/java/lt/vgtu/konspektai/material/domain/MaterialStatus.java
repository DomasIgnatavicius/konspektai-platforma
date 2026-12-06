package lt.vgtu.konspektai.material.domain;

/** Medžiagos būsenos (7.7 pav.). */
public enum MaterialStatus {
    DRAFT("Juodraštis"),
    PUBLISHED("Paskelbta"),
    REMOVED("Pašalinta");

    private final String label;

    MaterialStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
