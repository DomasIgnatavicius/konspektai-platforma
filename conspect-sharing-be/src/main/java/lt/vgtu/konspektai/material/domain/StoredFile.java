package lt.vgtu.konspektai.material.domain;

import java.util.UUID;

/** Failo formos medžiagos failas: saugyklos raktas ir metaduomenys. */
public record StoredFile(UUID id, UUID materialId, String storageKey, String originalName, String mimeType,
                         long sizeBytes, ScanStatus scanStatus) {

    /** PDF ir paveikslėliai rodomi naršyklėje. */
    public boolean isPreviewable() {
        return mimeType != null && (mimeType.equals("application/pdf") || mimeType.startsWith("image/"));
    }

    public boolean isClean() {
        return scanStatus == ScanStatus.CLEAN;
    }
}
