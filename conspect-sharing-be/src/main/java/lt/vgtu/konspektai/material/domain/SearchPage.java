package lt.vgtu.konspektai.material.domain;

import java.util.List;

public record SearchPage(List<SearchHit> items, long total, int page, int totalPages) {
}
