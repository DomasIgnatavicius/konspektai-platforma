package lt.vgtu.konspektai.material.dto;

import java.util.UUID;

import lombok.Data;

/** Paieškos užklausos parametrai ({@code ?q=&universityId=…&sort=date|rating&page=}). */
@Data
public class SearchParams {

    private String q;
    private UUID universityId;
    private UUID programId;
    private UUID subjectId;
    private UUID topicId;
    private UUID typeId;
    private String sort = "date";
    private int page;
}
