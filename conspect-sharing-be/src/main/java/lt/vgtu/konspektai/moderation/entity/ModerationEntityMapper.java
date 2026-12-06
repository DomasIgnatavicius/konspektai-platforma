package lt.vgtu.konspektai.moderation.entity;

import lt.vgtu.konspektai.moderation.domain.ContentReport;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Pranešimo esybė → domeno modelis (objekto tipas ir raktas išvedami iš užpildyto stulpelio). */
@Mapper
public interface ModerationEntityMapper {

    @Mapping(target = "targetType", expression = "java(entity.targetType())")
    @Mapping(target = "targetId", expression = "java(entity.targetId())")
    ContentReport toDomain(ContentReportEntity entity);
}
