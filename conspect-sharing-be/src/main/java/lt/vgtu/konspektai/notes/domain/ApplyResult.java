package lt.vgtu.konspektai.notes.domain;

/**
 * Redagavimo pakeitimo rezultatas: pritaikytas (nauja revizija) arba {@code resync} – klientas turi
 * persikrauti turinį, nes jo bazinė revizija nebežinoma.
 */
public record ApplyResult(boolean resync, long revision, String content) {

    public static ApplyResult applied(long revision, String content) {
        return new ApplyResult(false, revision, content);
    }

    public static ApplyResult resync(long revision, String content) {
        return new ApplyResult(true, revision, content);
    }
}
