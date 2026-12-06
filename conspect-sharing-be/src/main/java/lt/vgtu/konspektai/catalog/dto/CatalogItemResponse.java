package lt.vgtu.konspektai.catalog.dto;

import java.util.UUID;

public record CatalogItemResponse(UUID id, String name, UUID parentId) {
}
