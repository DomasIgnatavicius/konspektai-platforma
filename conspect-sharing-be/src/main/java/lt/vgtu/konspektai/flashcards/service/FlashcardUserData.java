package lt.vgtu.konspektai.flashcards.service;

import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.flashcards.repository.FlashcardRepository;
import lt.vgtu.konspektai.flashcards.repository.FlashcardSetRepository;
import lt.vgtu.konspektai.material.domain.MaterialForm;
import lt.vgtu.konspektai.material.domain.MaterialStatus;
import lt.vgtu.konspektai.material.service.MaterialService;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
@RequiredArgsConstructor
public class FlashcardUserData implements UserDataContributor {

    private final FlashcardSetRepository sets;
    private final FlashcardRepository cards;
    private final MaterialService materialService;

    @Override
    public String section() {
        return "flashcards";
    }

    @Override
    public Object export(UUID userId) {
        return materialService.summariesByAuthor(userId, MaterialForm.FLASHCARDS).stream()
                .map(m -> Map.of("title", m.title(), "cards", cards.findBySetIdOrderBySortOrderAsc(m.id()).stream()
                        .map(c -> Map.of("question", c.getQuestion(), "answer", c.getAnswer()))
                        .toList()))
                .toList();
    }

    @Override
    public void erase(UUID userId) {
        materialService.summariesByAuthor(userId, MaterialForm.FLASHCARDS).stream()
                .filter(m -> m.status() == MaterialStatus.DRAFT)
                .forEach(m -> {
                    cards.deleteBySetId(m.id());
                    sets.deleteById(m.id());
                });
        sets.flush();
    }
}
