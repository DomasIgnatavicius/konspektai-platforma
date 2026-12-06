package lt.vgtu.konspektai.material.dto;

import java.util.List;

public record SearchResponse(List<ResultResponse> items, long total, int page, int totalPages) {
}
