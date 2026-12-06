package lt.vgtu.konspektai.material.dto;

import java.time.Instant;
import java.util.UUID;

public record MineResponse(UUID id, String title, String form, String formLabel, String status, String statusLabel,
                           Instant updatedAt, double ratingAvg) {
}
