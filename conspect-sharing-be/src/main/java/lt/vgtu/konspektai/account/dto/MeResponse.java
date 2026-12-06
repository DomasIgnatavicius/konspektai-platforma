package lt.vgtu.konspektai.account.dto;

import java.util.UUID;

/** Prisijungusio vartotojo duomenys klientui. */
public record MeResponse(UUID id, String email, String displayName, String role, boolean admin, String timezone) {
}
