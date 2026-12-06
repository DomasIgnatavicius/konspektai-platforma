package lt.vgtu.konspektai.catalog.service;

import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.vgtu.konspektai.catalog.entity.MaterialTypeEntity;
import lt.vgtu.konspektai.catalog.entity.StudyGroupEntity;
import lt.vgtu.konspektai.catalog.entity.StudyProgramEntity;
import lt.vgtu.konspektai.catalog.entity.SubjectEntity;
import lt.vgtu.konspektai.catalog.entity.TopicEntity;
import lt.vgtu.konspektai.catalog.entity.UniversityEntity;
import lt.vgtu.konspektai.catalog.repository.MaterialTypeRepository;
import lt.vgtu.konspektai.catalog.repository.StudyGroupRepository;
import lt.vgtu.konspektai.catalog.repository.StudyProgramRepository;
import lt.vgtu.konspektai.catalog.repository.SubjectRepository;
import lt.vgtu.konspektai.catalog.repository.TopicRepository;
import lt.vgtu.konspektai.catalog.repository.UniversityRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Pradinė studijų klasifikacija tuščiai duomenų bazei. */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class CatalogSeeder implements ApplicationRunner {

    private final UniversityRepository universities;
    private final StudyProgramRepository programs;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final MaterialTypeRepository types;
    private final StudyGroupRepository groups;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (universities.count() > 0) {
            return;
        }
        log.info("Kuriama pradinė studijų klasifikacija");
        seedProgram("VILNIUS TECH", "Programų inžinerija", List.of("PRIf-23/1", "PRIf-23/2"), Map.of(
                "Informacinės sistemos programų kūrimas", List.of("Reikalavimų specifikacija", "Projektavimas", "Testavimas"),
                "Duomenų bazės", List.of("SQL", "Normalizacija"),
                "Matematinė analizė", List.of("Ribos", "Išvestinės", "Integralai")));
        seedProgram("VILNIUS TECH", "Informatikos inžinerija", List.of("IIf-23"), Map.of(
                "Algoritmai ir duomenų struktūros", List.of("Rikiavimas", "Grafai")));
        seedProgram("Vilniaus universitetas", "Matematika", List.of("MAT-23"), Map.of(
                "Tiesinė algebra", List.of("Matricos", "Vektorinės erdvės")));
        seedProgram("Kauno technologijos universitetas", "Elektronikos inžinerija", List.of("EE-23"), Map.of(
                "Fizika", List.of("Mechanika", "Elektra")));
        for (String type : List.of("Konspektas", "Santrauka", "Uždavinių sprendimai", "Formulių lapas", "Mokymosi kortelės", "Kita")) {
            types.save(new MaterialTypeEntity(type));
        }
    }

    private void seedProgram(String universityName, String programName, List<String> groupNames,
                             Map<String, List<String>> subjectsWithTopics) {
        UniversityEntity university = universities.findAll().stream()
                .filter(u -> u.getName().equals(universityName))
                .findFirst()
                .orElseGet(() -> universities.save(new UniversityEntity(universityName)));
        StudyProgramEntity program = programs.save(new StudyProgramEntity(university, programName));
        groupNames.forEach(g -> groups.save(new StudyGroupEntity(program, g)));
        subjectsWithTopics.forEach((subjectName, topicNames) -> {
            SubjectEntity subject = subjects.save(new SubjectEntity(program, subjectName));
            topicNames.forEach(t -> topics.save(new TopicEntity(subject, t)));
        });
    }
}
