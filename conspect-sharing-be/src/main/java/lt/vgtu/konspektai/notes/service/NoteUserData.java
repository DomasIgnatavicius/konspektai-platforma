package lt.vgtu.konspektai.notes.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.material.domain.MaterialForm;
import lt.vgtu.konspektai.material.domain.MaterialStatus;
import lt.vgtu.konspektai.material.service.MaterialService;
import lt.vgtu.konspektai.notes.entity.NoteEntity;
import lt.vgtu.konspektai.notes.repository.CoAuthorshipRepository;
import lt.vgtu.konspektai.notes.repository.NoteRepository;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
@RequiredArgsConstructor
public class NoteUserData implements UserDataContributor {

    private final NoteRepository notes;
    private final CoAuthorshipRepository coauthors;
    private final MaterialService materialService;

    @Override
    public String section() {
        return "notes";
    }

    @Override
    public Object export(UUID userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("authored", materialService.summariesByAuthor(userId, MaterialForm.NOTE).stream()
                .map(m -> Map.of("title", m.title(),
                        "content", notes.findById(m.id()).map(NoteEntity::getContent).orElse("")))
                .toList());
        data.put("coauthorOf", coauthors.findByUserId(userId).stream()
                .map(c -> Map.of("noteId", c.getNoteId().toString(), "status", c.getStatus().name()))
                .toList());
        return data;
    }

    @Override
    public void erase(UUID userId) {
        coauthors.deleteByUserId(userId);
        materialService.summariesByAuthor(userId, MaterialForm.NOTE).stream()
                .filter(m -> m.status() == MaterialStatus.DRAFT)
                .forEach(m -> {
                    coauthors.deleteByNoteId(m.id());
                    notes.deleteById(m.id());
                });
        notes.flush();
    }
}
