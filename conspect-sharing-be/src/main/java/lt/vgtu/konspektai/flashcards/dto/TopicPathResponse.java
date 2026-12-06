package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

public record TopicPathResponse(UUID topicId, String topicName, UUID subjectId, String subjectName, UUID programId,
                                String programName, UUID universityId, String universityName) {
}
