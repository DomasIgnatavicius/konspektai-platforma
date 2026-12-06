package lt.vgtu.konspektai.material.dto;

import java.util.UUID;

public record UploadResponse(UUID materialId, boolean pendingScan) {
}
