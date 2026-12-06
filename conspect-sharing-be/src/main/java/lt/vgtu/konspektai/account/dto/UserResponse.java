package lt.vgtu.konspektai.account.dto;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String email, String displayName, String role, String status, Instant createdAt) {
}
