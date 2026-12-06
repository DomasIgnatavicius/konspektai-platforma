package lt.vgtu.konspektai.material.domain;

import lt.vgtu.konspektai.catalog.domain.TopicPath;

/** Paieškos rezultatas su klasifikacija ir autoriaus vardu. */
public record SearchHit(Material material, String typeName, TopicPath path, String authorName) {
}
