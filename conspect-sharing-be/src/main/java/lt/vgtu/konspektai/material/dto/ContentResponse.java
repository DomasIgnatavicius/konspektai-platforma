package lt.vgtu.konspektai.material.dto;

/** Konspekto ar kortelių turinys (saugus HTML) ir papildomas veiksmas. */
public record ContentResponse(String html, String actionLabel, String actionUrl) {
}
