package lt.vgtu.konspektai.account.domain;

import java.util.UUID;

import lt.vgtu.konspektai.shared.Role;

public record UserSummary(UUID id, String email, String displayName, Role role, String timezone, boolean active) {
}
