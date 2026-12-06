package lt.vgtu.konspektai.catalog.entity;

import lt.vgtu.konspektai.catalog.domain.CatalogItem;
import lt.vgtu.konspektai.catalog.domain.TopicPath;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Klasifikatorių esybės → domeno modeliai. */
@Mapper
public interface CatalogEntityMapper {

    @Mapping(target = "parentId", ignore = true)
    CatalogItem toItem(UniversityEntity entity);

    @Mapping(target = "parentId", source = "university.id")
    CatalogItem toItem(StudyProgramEntity entity);

    @Mapping(target = "parentId", source = "program.id")
    CatalogItem toItem(SubjectEntity entity);

    @Mapping(target = "parentId", source = "subject.id")
    CatalogItem toItem(TopicEntity entity);

    @Mapping(target = "parentId", ignore = true)
    CatalogItem toItem(MaterialTypeEntity entity);

    @Mapping(target = "parentId", source = "program.id")
    CatalogItem toItem(StudyGroupEntity entity);

    @Mapping(target = "topicId", source = "id")
    @Mapping(target = "topicName", source = "name")
    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "programId", source = "subject.program.id")
    @Mapping(target = "programName", source = "subject.program.name")
    @Mapping(target = "universityId", source = "subject.program.university.id")
    @Mapping(target = "universityName", source = "subject.program.university.name")
    TopicPath toPath(TopicEntity entity);
}
