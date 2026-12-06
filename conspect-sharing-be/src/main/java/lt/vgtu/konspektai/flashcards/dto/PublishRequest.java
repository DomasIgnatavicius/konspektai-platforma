package lt.vgtu.konspektai.flashcards.dto;

import java.util.UUID;

/** Paskelbimo metaduomenys (2FR). */
public record PublishRequest(String title, String description, UUID topicId, UUID typeId, boolean rightsConfirmed) {
}
