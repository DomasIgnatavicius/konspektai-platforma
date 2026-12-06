package lt.vgtu.konspektai.notes.dto;

public record EditorResponse(NoteResponse note, String statusLabel, TopicPathResponse path) {
}
