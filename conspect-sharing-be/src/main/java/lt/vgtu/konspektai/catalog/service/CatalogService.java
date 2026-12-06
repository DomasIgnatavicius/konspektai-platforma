package lt.vgtu.konspektai.catalog.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.catalog.domain.CatalogItem;
import lt.vgtu.konspektai.catalog.domain.CatalogTree;
import lt.vgtu.konspektai.catalog.domain.TopicPath;
import lt.vgtu.konspektai.catalog.entity.CatalogEntityMapper;
import lt.vgtu.konspektai.catalog.repository.MaterialTypeRepository;
import lt.vgtu.konspektai.catalog.repository.MembershipRepository;
import lt.vgtu.konspektai.catalog.repository.StudyGroupRepository;
import lt.vgtu.konspektai.catalog.repository.StudyProgramRepository;
import lt.vgtu.konspektai.catalog.repository.SubjectRepository;
import lt.vgtu.konspektai.catalog.repository.TopicRepository;
import lt.vgtu.konspektai.catalog.repository.UniversityRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CatalogService {

    static final Comparator<CatalogItem> BY_NAME = Comparator.comparing(CatalogItem::name, String.CASE_INSENSITIVE_ORDER);

    private final UniversityRepository universities;
    private final StudyProgramRepository programs;
    private final SubjectRepository subjects;
    private final TopicRepository topics;
    private final MaterialTypeRepository types;
    private final StudyGroupRepository groups;
    private final MembershipRepository memberships;
    private final CatalogEntityMapper mapper;

    public CatalogTree tree() {
        return new CatalogTree(
                sorted(universities.findAll(), mapper::toItem),
                sorted(programs.findAll(), mapper::toItem),
                sorted(subjects.findAll(), mapper::toItem),
                sorted(topics.findAll(), mapper::toItem),
                sorted(types.findAll(), mapper::toItem),
                sorted(groups.findAll(), mapper::toItem));
    }

    public Optional<TopicPath> topicPath(UUID topicId) {
        return topicId == null ? Optional.empty() : topics.findById(topicId).map(mapper::toPath);
    }

    public Optional<List<UUID>> topicIdsUnder(UUID universityId, UUID programId, UUID subjectId, UUID topicId) {
        if (topicId != null) {
            return Optional.of(List.of(topicId));
        }
        List<TopicPath> all = topics.findAll().stream().map(mapper::toPath).toList();
        if (subjectId != null) {
            return Optional.of(idsWhere(all, p -> p.subjectId().equals(subjectId)));
        }
        if (programId != null) {
            return Optional.of(idsWhere(all, p -> p.programId().equals(programId)));
        }
        if (universityId != null) {
            return Optional.of(idsWhere(all, p -> p.universityId().equals(universityId)));
        }
        return Optional.empty();
    }

    public boolean materialTypeExists(UUID id) {
        return id != null && types.existsById(id);
    }

    public Optional<String> materialTypeName(UUID id) {
        return id == null ? Optional.empty() : types.findById(id).map(mapper::toItem).map(CatalogItem::name);
    }

    public boolean programExists(UUID id) {
        return id != null && programs.existsById(id);
    }

    public Optional<String> programName(UUID id) {
        return id == null ? Optional.empty()
                : programs.findById(id).map(p -> p.getName() + " (" + p.getUniversity().getName() + ")");
    }

    public boolean subjectExists(UUID id) {
        return id != null && subjects.existsById(id);
    }

    public Optional<String> subjectName(UUID id) {
        return id == null ? Optional.empty() : subjects.findById(id).map(mapper::toItem).map(CatalogItem::name);
    }

    public Optional<CatalogItem> group(UUID id) {
        return id == null ? Optional.empty() : groups.findById(id).map(mapper::toItem);
    }

    public boolean isMember(UUID userId, UUID groupId) {
        return userId != null && groupId != null && memberships.existsByUserIdAndGroupId(userId, groupId);
    }

    public List<UUID> memberIds(UUID groupId) {
        return memberships.findByGroupId(groupId).stream().map(m -> m.getUserId()).toList();
    }

    public List<CatalogItem> groupsOf(UUID userId) {
        return sorted(memberships.findByUserId(userId), m -> mapper.toItem(m.getGroup()));
    }

    private static <T> List<CatalogItem> sorted(List<T> entities, Function<T, CatalogItem> toItem) {
        return entities.stream().map(toItem).sorted(BY_NAME).toList();
    }

    private static List<UUID> idsWhere(List<TopicPath> paths, java.util.function.Predicate<TopicPath> filter) {
        return paths.stream().filter(filter).map(TopicPath::topicId).toList();
    }

}
