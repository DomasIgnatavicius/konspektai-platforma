package lt.vgtu.konspektai.catalog.domain;

import java.util.UUID;

/** Temos vieta klasifikacijoje: tema → dalykas → programa → universitetas. */
public record TopicPath(
        UUID topicId, String topicName,
        UUID subjectId, String subjectName,
        UUID programId, String programName,
        UUID universityId, String universityName) {
}
