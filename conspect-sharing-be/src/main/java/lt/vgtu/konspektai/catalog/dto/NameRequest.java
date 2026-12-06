package lt.vgtu.konspektai.catalog.dto;

import java.util.UUID;

public record NameRequest(String name, UUID parentId) {
}
