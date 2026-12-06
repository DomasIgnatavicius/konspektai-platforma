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
@Table(name = "study_program")
@Getter
@Setter
@NoArgsConstructor
public class StudyProgramEntity {

    @Id
    private UUID id = UUID.randomUUID();

    @ManyToOne(optional = false)
    @JoinColumn(name = "university_id")
    private UniversityEntity university;

    private String name;

    public StudyProgramEntity(UniversityEntity university, String name) {
        this.university = university;
        this.name = name;
    }
}
