package lt.vgtu.konspektai.audit.entity;

import java.util.List;
import java.util.UUID;

import lt.vgtu.konspektai.audit.domain.AuditRecord;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Esybė ↔ domeno modelis. */
@Mapper
public interface AuditEntityMapper {

    AuditRecord toRecord(AuditEntryEntity entity);

    List<AuditRecord> toRecords(List<AuditEntryEntity> entities);

    @Mapping(target = "actorId", source = "actorId")
    AuditEntryEntity toEntity(AuditRecord record, UUID actorId);
}
