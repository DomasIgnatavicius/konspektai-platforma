package lt.vgtu.konspektai.notes.dto;

import java.util.List;

import lt.vgtu.konspektai.material.domain.MaterialMetadata;
import lt.vgtu.konspektai.notes.domain.NoteEditor;
import lt.vgtu.konspektai.notes.domain.NoteSummary;
import lt.vgtu.konspektai.notes.domain.TextOp;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** API užklausos → domeno modeliai ir domeno modeliai → API atsakymai. */
@Mapper
public interface NoteDtoMapper {

    @Mapping(target = "deleteCount", source = "del")
    @Mapping(target = "insert", source = "ins")
    @Mapping(target = "transformAgainst", ignore = true)
    TextOp toOp(CollabMessage message);

    MaterialMetadata toMetadata(PublishRequest request);

    @Mapping(target = "id", source = "material.id")
    @Mapping(target = "title", source = "material.title")
    @Mapping(target = "status", source = "material.status")
    @Mapping(target = "statusLabel", source = "material.status.label")
    @Mapping(target = "updatedAt", source = "material.updatedAt")
    NoteRowResponse toResponse(NoteSummary note);

    List<NoteRowResponse> toResponses(List<NoteSummary> notes);

    @Mapping(target = "note", source = "editor")
    @Mapping(target = "statusLabel", source = "material.status.label")
    EditorResponse toResponse(NoteEditor editor);

    NoteResponse toNoteResponse(NoteEditor editor);
}
