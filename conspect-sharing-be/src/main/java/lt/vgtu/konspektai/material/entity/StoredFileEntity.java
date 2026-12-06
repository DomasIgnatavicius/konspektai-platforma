package lt.vgtu.konspektai.material.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lt.vgtu.konspektai.material.domain.ScanStatus;

/** Failo formos medžiagos failas; baitai – failų saugykloje, čia – raktas ir metaduomenys. */
@Entity
@Table(name = "stored_file")
@Getter
@Setter
@NoArgsConstructor
public class StoredFileEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private UUID materialId;
    private String storageKey;
    private String originalName;
    private String mimeType;
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    private ScanStatus scanStatus;

}
