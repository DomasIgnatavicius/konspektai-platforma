package lt.vgtu.konspektai.audit.dto;

import java.util.List;

import lt.vgtu.konspektai.audit.domain.AuditRecord;

import org.mapstruct.Mapper;

/** Domeno modelis → API atsakymas. */
@Mapper
public interface AuditDtoMapper {

    List<AuditEntryResponse> toResponses(List<AuditRecord> records);
}
