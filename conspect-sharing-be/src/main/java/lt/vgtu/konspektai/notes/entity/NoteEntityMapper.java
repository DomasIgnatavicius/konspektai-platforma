package lt.vgtu.konspektai.notes.entity;

import lt.vgtu.konspektai.notes.domain.NoteSnapshot;

import org.mapstruct.Mapper;

/** Konspekto esybė → domeno modelis. */
@Mapper
public interface NoteEntityMapper {

    NoteSnapshot toSnapshot(NoteEntity entity);
}
