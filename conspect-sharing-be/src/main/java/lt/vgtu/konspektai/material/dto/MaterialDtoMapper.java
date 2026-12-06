package lt.vgtu.konspektai.material.dto;

import java.util.List;

import lt.vgtu.konspektai.material.domain.Material;
import lt.vgtu.konspektai.material.domain.MaterialDetails;
import lt.vgtu.konspektai.material.domain.MaterialMetadata;
import lt.vgtu.konspektai.material.domain.SearchCriteria;
import lt.vgtu.konspektai.material.domain.SearchHit;
import lt.vgtu.konspektai.material.domain.SearchPage;
import lt.vgtu.konspektai.material.domain.StoredFile;
import lt.vgtu.konspektai.material.domain.UploadOutcome;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** API užklausos → domeno modeliai ir domeno modeliai → API atsakymai. */
@Mapper
public interface MaterialDtoMapper {

    MaterialMetadata toMetadata(MetadataRequest request);

    @Mapping(target = "query", source = "q")
    SearchCriteria toCriteria(SearchParams params);

    SearchResponse toResponse(SearchPage page);

    @Mapping(target = "id", source = "material.id")
    @Mapping(target = "title", source = "material.title")
    @Mapping(target = "form", source = "material.form")
    @Mapping(target = "formLabel", source = "material.form.label")
    @Mapping(target = "publishedAt", source = "material.publishedAt")
    @Mapping(target = "ratingAvg", source = "material.ratingAvg")
    @Mapping(target = "ratingCount", source = "material.ratingCount")
    ResultResponse toResponse(SearchHit hit);

    @Mapping(target = "formLabel", source = "form.label")
    @Mapping(target = "statusLabel", source = "status.label")
    MineResponse toMineResponse(Material material);

    List<MineResponse> toMineResponses(List<Material> materials);

    UploadResponse toResponse(UploadOutcome outcome);

    @Mapping(target = "id", source = "material.id")
    @Mapping(target = "title", source = "material.title")
    @Mapping(target = "description", source = "material.description")
    @Mapping(target = "form", source = "material.form")
    @Mapping(target = "formLabel", source = "material.form.label")
    @Mapping(target = "status", source = "material.status")
    @Mapping(target = "statusLabel", source = "material.status.label")
    @Mapping(target = "topicId", source = "material.topicId")
    @Mapping(target = "typeId", source = "material.typeId")
    @Mapping(target = "publishedAt", source = "material.publishedAt")
    @Mapping(target = "downloadCount", source = "material.downloadCount")
    @Mapping(target = "ratingAvg", source = "material.ratingAvg")
    @Mapping(target = "ratingCount", source = "material.ratingCount")
    @Mapping(target = "rightsConfirmed", source = "material.rightsConfirmed")
    MaterialDetailResponse toResponse(MaterialDetails details);

    @Mapping(target = "name", source = "originalName")
    @Mapping(target = "size", source = "sizeBytes")
    FileInfoResponse toResponse(StoredFile file);
}
