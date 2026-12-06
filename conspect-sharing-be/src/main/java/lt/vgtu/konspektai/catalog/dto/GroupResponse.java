package lt.vgtu.konspektai.catalog.dto;

import java.util.UUID;

public record GroupResponse(UUID id, String name, String programName, boolean member) {
}
