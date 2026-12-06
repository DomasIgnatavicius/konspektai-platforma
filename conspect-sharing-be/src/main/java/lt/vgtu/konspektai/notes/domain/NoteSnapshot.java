package lt.vgtu.konspektai.notes.domain;

/** Konspekto turinys ir jo versija (revizija). */
public record NoteSnapshot(long revision, String content) {
}
