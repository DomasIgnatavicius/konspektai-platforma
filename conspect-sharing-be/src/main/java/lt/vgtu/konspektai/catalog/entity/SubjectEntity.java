package lt.vgtu.konspektai.catalog.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subject")
@Getter
@Setter
@NoArgsConstructor
public class SubjectEntity {

    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(optional = false)
    @JoinColumn(name = "program_id")
    private StudyProgramEntity program;

    private String name;

    public SubjectEntity(StudyProgramEntity program, String name) {
        this.program = program;
        this.name = name;
    }
}
