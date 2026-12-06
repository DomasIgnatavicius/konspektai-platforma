package lt.vgtu.konspektai.material.domain;

import java.util.UUID;

/** Įkėlimo rezultatas; {@code pendingScan} – failas laukia antivirusinės patikros karantine. */
public record UploadOutcome(UUID materialId, boolean pendingScan) {
}
