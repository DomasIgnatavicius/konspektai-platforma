package lt.vgtu.konspektai.account.domain;

public enum AccountStatus {
    /** Laukia el. pašto patvirtinimo. */
    PENDING,
    ACTIVE,
    BLOCKED,
    /** Paskyra ištrinta, asmens duomenys pašalinti (12NFR). */
    DELETED
}
