package lt.vgtu.konspektai.moderation.domain;

/** Pranešimas su objekto aprašu ir dalyvių vardais administratoriaus peržiūrai. */
public record ReportDetails(ContentReport report, String targetTitle, String targetPreview, String targetLink,
                            String reporterName, String reviewerName) {
}
