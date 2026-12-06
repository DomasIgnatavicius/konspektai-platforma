package lt.vgtu.konspektai.material.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.material.domain.MaterialStatus;
import lt.vgtu.konspektai.material.repository.CommentRepository;
import lt.vgtu.konspektai.material.repository.MaterialRepository;
import lt.vgtu.konspektai.material.repository.RatingRepository;
import lt.vgtu.konspektai.material.repository.StoredFileRepository;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Medžiagos BDAR duomenys. Vykdoma po konspektų ir kortelių modulių (žemesnis prioritetas),
 * nes jų įrašai remiasi medžiagos įrašais.
 */
@Component
@Order(90)
@RequiredArgsConstructor
public class MaterialUserData implements UserDataContributor {

    private final MaterialRepository materials;
    private final StoredFileRepository files;
    private final RatingRepository ratings;
    private final CommentRepository comments;
    private final FileStorage storage;

    @Override
    public String section() {
        return "materials";
    }

    @Override
    public Object export(UUID userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("authored", materials.findByAuthorId(userId).stream()
                .map(m -> Map.of("title", m.getTitle(), "form", m.getForm().name(), "status", m.getStatus().name()))
                .toList());
        data.put("ratings", ratings.findByUserId(userId).stream()
                .map(r -> Map.of("materialId", r.getMaterialId().toString(), "score", r.getScore()))
                .toList());
        data.put("comments", comments.findByAuthorId(userId).stream()
                .map(c -> Map.of("materialId", c.getMaterialId().toString(), "body", c.getBody(), "status", c.getStatus().name()))
                .toList());
        return data;
    }

    @Override
    public void erase(UUID userId) {
        // Vertinimai susieti su asmeniu – šalinami, o vidurkiai perskaičiuojami.
        ratings.findByUserId(userId).forEach(r -> {
            ratings.delete(r);
            ratings.flush();
            materials.findById(r.getMaterialId()).ifPresent(m -> {
                m.setRatingAvg(ratings.averageScore(m.getId()));
                m.setRatingCount((int) ratings.countByMaterialId(m.getId()));
            });
        });
        // Nepaskelbti juodraščiai – privatūs duomenys, šalinami.
        materials.findByAuthorIdAndStatus(userId, MaterialStatus.DRAFT).forEach(m -> {
            files.findByMaterialId(m.getId()).ifPresent(f -> {
                storage.deleteQuietly(f.getStorageKey());
                files.delete(f);
            });
            materials.delete(m);
        });
    }
}
