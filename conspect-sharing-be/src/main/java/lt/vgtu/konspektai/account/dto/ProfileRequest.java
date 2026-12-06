package lt.vgtu.konspektai.account.dto;

import java.util.UUID;

public record ProfileRequest(String displayName, String timezone, UUID programId) {
}
