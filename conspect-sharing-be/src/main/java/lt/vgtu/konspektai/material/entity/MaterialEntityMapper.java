package lt.vgtu.konspektai.material.entity;

import java.util.List;

import lt.vgtu.konspektai.material.domain.CommentSummary;
import lt.vgtu.konspektai.material.domain.Material;
import lt.vgtu.konspektai.material.domain.MaterialSummary;
import lt.vgtu.konspektai.material.domain.StoredFile;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Medžiagos esybės → domeno modeliai ir modulio API santraukos. */
@Mapper
public interface MaterialEntityMapper {

    Material toDomain(MaterialEntity entity);

    List<Material> toDomain(List<MaterialEntity> entities);

    MaterialSummary toSummary(MaterialEntity entity);

    List<MaterialSummary> toSummaries(List<MaterialEntity> entities);

    StoredFile toDomain(StoredFileEntity entity);

    @Mapping(target = "visible", expression = "java(entity.getStatus() == lt.vgtu.konspektai.material.domain.CommentStatus.VISIBLE)")
    CommentSummary toSummary(CommentEntity entity);
}
