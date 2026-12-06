package lt.vgtu.konspektai.material.domain;

/** Antivirusinės patikros rezultatas (4NFR). */
public enum ScanStatus {
    CLEAN,
    INFECTED,
    /** Tikrintuvas nepasiekiamas – failas lieka karantine, medžiaga neviešinama. */
    UNAVAILABLE
}
