package lt.vgtu.konspektai.flashcards.entity;

import java.util.List;

import lt.vgtu.konspektai.flashcards.domain.Flashcard;

import org.mapstruct.Mapper;

/** Kortelių esybės → domeno modeliai. */
@Mapper
public interface FlashcardEntityMapper {

    Flashcard toDomain(FlashcardEntity entity);

    List<Flashcard> toDomain(List<FlashcardEntity> entities);
}
