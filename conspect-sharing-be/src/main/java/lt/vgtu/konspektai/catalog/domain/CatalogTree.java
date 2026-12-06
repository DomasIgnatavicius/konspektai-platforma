package lt.vgtu.konspektai.catalog.domain;

import java.util.List;

/** Visa studijų klasifikacija formoms ir paieškos filtrams. */
public record CatalogTree(
        List<CatalogItem> universities,
        List<CatalogItem> programs,
        List<CatalogItem> subjects,
        List<CatalogItem> topics,
        List<CatalogItem> types,
        List<CatalogItem> groups) {
}
