package lt.vgtu.konspektai.account.dto;

import java.util.UUID;

public record GroupItemResponse(UUID id, String name, UUID parentId) {
}
