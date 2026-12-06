package lt.vgtu.konspektai.catalog.domain;

import java.util.UUID;

/** Klasifikatoriaus įrašas su tėvinio įrašo identifikatoriumi (pvz., programa → universitetas). */
public record CatalogItem(UUID id, String name, UUID parentId) {
}
