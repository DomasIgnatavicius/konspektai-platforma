package lt.vgtu.konspektai.catalog.service;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.catalog.domain.CatalogKind;
import lt.vgtu.konspektai.catalog.domain.StudyGroup;
import lt.vgtu.konspektai.catalog.entity.MaterialTypeEntity;
import lt.vgtu.konspektai.catalog.entity.MembershipEntity;
import lt.vgtu.konspektai.catalog.entity.StudyGroupEntity;
import lt.vgtu.konspektai.catalog.entity.StudyProgramEntity;
import lt.vgtu.konspektai.catalog.entity.SubjectEntity;
import lt.vgtu.konspektai.catalog.entity.TopicEntity;
import lt.vgtu.konspektai.catalog.entity.UniversityEntity;
import lt.vgtu.konspektai.catalog.repository.MaterialTypeRepository;
import lt.vgtu.konspektai.catalog.repository.MembershipRepository;
import lt.vgtu.konspektai.catalog.repository.StudyGroupRepository;
import lt.vgtu.konspektai.catalog.repository.StudyProgramRepository;
import lt.vgtu.konspektai.catalog.repository.SubjectRepository;
import lt.vgtu.konspektai.catalog.repository.TopicRepository;
import lt.vgtu.konspektai.catalog.repository.UniversityRepository;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.NotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Klasifikatorių administravimas (13FR) ir narystė studijų grupėse (U29).
 */
@Service
@Transactional
@RequiredArgsConstructor
public class CatalogAdminService {

    private final UniversityRepository universities;
    private final StudyProgramRepository programs;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final MaterialTypeRepository types;
    private final StudyGroupRepository groups;
    private final MembershipRepository memberships;
    private final Clock clock;

    public void create(CatalogKind kind, String rawName, UUID parentId) {
        String name = requireName(rawName);
        switch (kind) {
            case UNIVERSITY -> {
                if (universities.existsByNameIgnoreCase(name)) throw duplicate(kind);
                universities.save(new UniversityEntity(name));
            }
            case PROGRAM -> {
                UniversityEntity parent = universities.findById(requireParent(parentId)).orElseThrow(this::parentMissing);
                if (programs.existsByUniversityIdAndNameIgnoreCase(parent.getId(), name)) throw duplicate(kind);
                programs.save(new StudyProgramEntity(parent, name));
            }
            case SUBJECT -> {
                StudyProgramEntity parent = programs.findById(requireParent(parentId)).orElseThrow(this::parentMissing);
                if (subjects.existsByProgramIdAndNameIgnoreCase(parent.getId(), name)) throw duplicate(kind);
                subjects.save(new SubjectEntity(parent, name));
            }
            case TOPIC -> {
                SubjectEntity parent = subjects.findById(requireParent(parentId)).orElseThrow(this::parentMissing);
                if (topics.existsBySubjectIdAndNameIgnoreCase(parent.getId(), name)) throw duplicate(kind);
                topics.save(new TopicEntity(parent, name));
            }
            case TYPE -> {
                if (types.existsByNameIgnoreCase(name)) throw duplicate(kind);
                types.save(new MaterialTypeEntity(name));
            }
            case GROUP -> {
                StudyProgramEntity parent = programs.findById(requireParent(parentId)).orElseThrow(this::parentMissing);
                if (groups.existsByProgramIdAndNameIgnoreCase(parent.getId(), name)) throw duplicate(kind);
                groups.save(new StudyGroupEntity(parent, name));
            }
        }
    }

    public void rename(CatalogKind kind, UUID id, String rawName) {
        String name = requireName(rawName);
        switch (kind) {
            case UNIVERSITY -> universities.findById(id).orElseThrow(this::missing).setName(name);
            case PROGRAM -> programs.findById(id).orElseThrow(this::missing).setName(name);
            case SUBJECT -> subjects.findById(id).orElseThrow(this::missing).setName(name);
            case TOPIC -> topics.findById(id).orElseThrow(this::missing).setName(name);
            case TYPE -> types.findById(id).orElseThrow(this::missing).setName(name);
            case GROUP -> groups.findById(id).orElseThrow(this::missing).setName(name);
        }
        try {
            universities.flush();
        } catch (DataIntegrityViolationException e) {
            throw duplicate(kind);
        }
    }

    /**
     * Pašalina klasifikatorių. Naudojamos kategorijos (su susieta medžiaga, atsiskaitymais,
     * vartotojais ar vaikiniais įrašais) pašalinti neleidžiama – tai užtikrina išoriniai raktai.
     */
    public void delete(CatalogKind kind, UUID id) {
        JpaRepository<?, UUID> repository = switch (kind) {
            case UNIVERSITY -> universities;
            case PROGRAM -> programs;
            case SUBJECT -> subjects;
            case TOPIC -> topics;
            case TYPE -> types;
            case GROUP -> groups;
        };
        if (!repository.existsById(id)) {
            throw missing();
        }
        try {
            repository.deleteById(id);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Kategorija naudojama – pirmiausia priskirkite susijusius įrašus kitai kategorijai.");
        }
    }

    public void join(UUID userId, UUID groupId) {
        StudyGroupEntity group = groups.findById(groupId).orElseThrow(this::missing);
        if (memberships.existsByUserIdAndGroupId(userId, groupId)) {
            return;
        }
        MembershipEntity m = new MembershipEntity();
        m.setUserId(userId);
        m.setGroup(group);
        m.setJoinedAt(clock.instant());
        memberships.save(m);
    }

    /** Visos studijų grupės su požymiu, ar vartotojas yra jų narys (U29). */
    @Transactional(readOnly = true)
    public List<StudyGroup> groupsFor(UUID userId) {
        Set<UUID> mine = memberships.findByUserId(userId).stream().map(m -> m.getGroup().getId()).collect(Collectors.toSet());
        return groups.findAll().stream()
                .map(g -> new StudyGroup(g.getId(), g.getName(), g.getProgram().getName(), mine.contains(g.getId())))
                .sorted(Comparator.comparing(StudyGroup::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public void leave(UUID userId, UUID groupId) {
        memberships.findByUserIdAndGroupId(userId, groupId).ifPresent(memberships::delete);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Pavadinimas privalomas.");
        }
        if (name.trim().length() > 200) {
            throw new BusinessException("Pavadinimas per ilgas (daugiausia 200 simbolių).");
        }
        return name.trim();
    }

    private static UUID requireParent(UUID parentId) {
        if (parentId == null) {
            throw new BusinessException("Pasirinkite tėvinį įrašą.");
        }
        return parentId;
    }

    private BusinessException duplicate(CatalogKind kind) {
        return new BusinessException(kind.getLabel() + " tokiu pavadinimu jau yra.");
    }

    private BusinessException parentMissing() {
        return new BusinessException("Tėvinis įrašas nerastas.");
    }

    private NotFoundException missing() {
        return new NotFoundException("Įrašas nerastas.");
    }
}
