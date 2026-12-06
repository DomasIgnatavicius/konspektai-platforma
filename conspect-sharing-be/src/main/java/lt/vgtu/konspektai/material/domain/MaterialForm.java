package lt.vgtu.konspektai.material.domain;

/** Medžiagos turinio forma: įkeltas failas, platformoje rengtas konspektas arba kortelių rinkinys. */
public enum MaterialForm {
    FILE("Failas"),
    NOTE("Konspektas"),
    FLASHCARDS("Kortelių rinkinys");

    private final String label;

    MaterialForm(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
