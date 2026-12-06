package lt.vgtu.konspektai.notes.domain;

/**
 * Teksto pakeitimas: nuo pozicijos {@code start} pašalinama {@code deleteCount} simbolių ir
 * įterpiamas {@code insert}. Lygiagretūs pakeitimai suderinami transformuojant poziciją
 * pagal jau pritaikytus pakeitimus (supaprastinta operacijų transformacija).
 */
public record TextOp(int start, int deleteCount, String insert) {

    public TextOp {
        if (start < 0 || deleteCount < 0) {
            throw new IllegalArgumentException("Neteisingas pakeitimas");
        }
        insert = insert == null ? "" : insert;
    }

    public boolean isNoop() {
        return deleteCount == 0 && insert.isEmpty();
    }

    public String applyTo(String text) {
        int s = Math.min(start, text.length());
        int e = Math.min(s + deleteCount, text.length());
        return text.substring(0, s) + insert + text.substring(e);
    }

    /**
     * Grąžina šį pakeitimą, perkeltą taip, kad jį būtų galima pritaikyti po {@code applied}.
     * Kai abu įterpia toje pačioje vietoje, anksčiau pritaikytas lieka pirmas.
     */
    public TextOp transformAgainst(TextOp applied) {
        int aStart = start;
        int aEnd = start + deleteCount;
        int bStart = applied.start;
        int bEnd = applied.start + applied.deleteCount;
        int bInsert = applied.insert.length();
        int delta = bInsert - applied.deleteCount;

        if (aStart >= bEnd) {
            return new TextOp(aStart + delta, deleteCount, insert);
        }
        if (aEnd <= bStart) {
            return this;
        }
        // Persidengiantys trynimai: jau ištrinta dalis antrą kartą netrinama.
        if (aStart < bStart) {
            return new TextOp(aStart, bStart - aStart, insert);
        }
        return new TextOp(bStart + bInsert, Math.max(0, aEnd - bEnd), insert);
    }

    /** Vienas pakeitimas, paverčiantis {@code before} į {@code after} (bendras prefiksas ir sufiksas). */
    public static TextOp diff(String before, String after) {
        int prefix = 0;
        int max = Math.min(before.length(), after.length());
        while (prefix < max && before.charAt(prefix) == after.charAt(prefix)) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < max - prefix
                && before.charAt(before.length() - 1 - suffix) == after.charAt(after.length() - 1 - suffix)) {
            suffix++;
        }
        return new TextOp(prefix, before.length() - prefix - suffix, after.substring(prefix, after.length() - suffix));
    }
}
