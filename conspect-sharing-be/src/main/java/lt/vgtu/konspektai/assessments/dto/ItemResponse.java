package lt.vgtu.konspektai.assessments.dto;

import java.util.UUID;

/** Dalykas arba grupė formos pasirinkimui. */
public record ItemResponse(UUID id, String name, UUID parentId) {
}
