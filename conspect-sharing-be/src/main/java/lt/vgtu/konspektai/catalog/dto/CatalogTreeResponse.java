package lt.vgtu.konspektai.catalog.dto;

import java.util.List;

public record CatalogTreeResponse(
        List<CatalogItemResponse> universities,
        List<CatalogItemResponse> programs,
        List<CatalogItemResponse> subjects,
        List<CatalogItemResponse> topics,
        List<CatalogItemResponse> types,
        List<CatalogItemResponse> groups) {
}
