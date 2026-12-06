package lt.vgtu.konspektai.moderation.dto;

/** Pranešimo pateikimo rezultatas: žinutė ir nuoroda, į kurią grąžinamas vartotojas. */
public record ReportedResponse(String message, String back) {
}
