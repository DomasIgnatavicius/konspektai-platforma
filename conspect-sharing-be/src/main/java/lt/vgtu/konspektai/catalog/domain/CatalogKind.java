package lt.vgtu.konspektai.catalog.domain;

/** Administruojamų klasifikatorių rūšys (13FR). */
public enum CatalogKind {
    UNIVERSITY("Universitetas", null),
    PROGRAM("Studijų programa", UNIVERSITY),
    SUBJECT("Dalykas", PROGRAM),
    TOPIC("Tema", SUBJECT),
    TYPE("Medžiagos tipas", null),
    GROUP("Studijų grupė", PROGRAM);

    private final String label;
    private final CatalogKind parent;

    CatalogKind(String label, CatalogKind parent) {
        this.label = label;
        this.parent = parent;
    }

    public String getLabel() {
        return label;
    }

    public CatalogKind getParent() {
        return parent;
    }
}
