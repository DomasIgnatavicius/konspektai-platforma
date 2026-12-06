package lt.vgtu.konspektai.material.dto;

import java.util.UUID;

import lombok.Data;

/** Medžiagos metaduomenys (multipart įkėlimo forma arba JSON redagavimui). */
@Data
public class MetadataRequest {

    private String title;
    private String description;
    private UUID topicId;
    private UUID typeId;
    private boolean rightsConfirmed;
}
