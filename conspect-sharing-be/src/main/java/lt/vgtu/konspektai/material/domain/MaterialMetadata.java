package lt.vgtu.konspektai.material.domain;

import java.util.UUID;

/** Paskelbimui būtini medžiagos metaduomenys (2FR). */
public record MaterialMetadata(String title, String description, UUID topicId, UUID typeId, boolean rightsConfirmed) {
}
