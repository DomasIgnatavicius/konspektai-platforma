package lt.vgtu.konspektai.account.dto;

import java.util.UUID;

public record RegisterRequest(String email, String displayName, String password, UUID programId) {
}
