package lt.vgtu.konspektai.flashcards.repository;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.flashcards.entity.FlashcardEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashcardRepository extends JpaRepository<FlashcardEntity, UUID> {

    List<FlashcardEntity> findBySetIdOrderBySortOrderAsc(UUID setId);

    long countBySetId(UUID setId);

    void deleteBySetId(UUID setId);
}
