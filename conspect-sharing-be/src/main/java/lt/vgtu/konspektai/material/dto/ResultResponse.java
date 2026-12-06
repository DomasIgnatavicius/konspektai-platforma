package lt.vgtu.konspektai.material.dto;

import java.time.Instant;
import java.util.UUID;

public record ResultResponse(UUID id, String title, String form, String formLabel, String typeName, TopicPathResponse path,
                             String authorName, Instant publishedAt, double ratingAvg, int ratingCount) {
}
