package lt.vgtu.konspektai.notes.repository;

import java.util.UUID;

import lt.vgtu.konspektai.notes.entity.NoteEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<NoteEntity, UUID> {
}
