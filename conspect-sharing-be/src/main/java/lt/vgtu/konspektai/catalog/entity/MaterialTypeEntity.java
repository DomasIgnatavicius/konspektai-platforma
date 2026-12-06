package lt.vgtu.konspektai.catalog.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "material_type")
@Getter
@Setter
@NoArgsConstructor
public class MaterialTypeEntity {

    @Id
    private UUID id = UUID.randomUUID();
    private String name;

    public MaterialTypeEntity(String name) {
        this.name = name;
    }
}
