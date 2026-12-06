package lt.vgtu.konspektai.catalog.dto;

import java.util.List;

import lt.vgtu.konspektai.catalog.domain.CatalogTree;
import lt.vgtu.konspektai.catalog.domain.StudyGroup;

import org.mapstruct.Mapper;

/** Domeno modeliai → API atsakymai. */
@Mapper
public interface CatalogDtoMapper {

    CatalogTreeResponse toResponse(CatalogTree tree);

    List<GroupResponse> toGroupResponses(List<StudyGroup> groups);
}
