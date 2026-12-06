package lt.vgtu.konspektai.material.domain;

/** Kitos formos (konspekto, kortelių) medžiagos atvaizdas peržiūros puslapyje ir veiksmo nuoroda. */
public record ContentView(String html, String actionLabel, String actionUrl) {
}
