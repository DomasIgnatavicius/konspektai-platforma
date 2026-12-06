package lt.vgtu.konspektai.material.dto;

public record FileInfoResponse(String name, long size, String mimeType, boolean previewable, boolean clean) {
}
