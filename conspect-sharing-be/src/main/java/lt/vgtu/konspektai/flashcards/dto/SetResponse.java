package lt.vgtu.konspektai.flashcards.dto;

public record SetResponse(SetBodyResponse set, String statusLabel, TopicPathResponse path) {
}
