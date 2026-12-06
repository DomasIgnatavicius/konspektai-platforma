package lt.vgtu.konspektai.material.domain;

import java.util.UUID;

/** Paieškos kriterijai: raktiniai žodžiai, klasifikacijos filtrai, rikiavimas ir puslapis. */
public record SearchCriteria(String query, UUID universityId, UUID programId, UUID subjectId, UUID topicId,
                             UUID typeId, String sort, int page) {
}
