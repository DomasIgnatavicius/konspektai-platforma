package lt.vgtu.konspektai.flashcards.repository;

import java.util.UUID;

import lt.vgtu.konspektai.flashcards.entity.FlashcardSetEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashcardSetRepository extends JpaRepository<FlashcardSetEntity, UUID> {
}
