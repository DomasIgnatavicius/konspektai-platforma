package lt.vgtu.konspektai.catalog.service;

import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.catalog.repository.MembershipRepository;
import lt.vgtu.konspektai.shared.UserDataContributor;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(40)
@RequiredArgsConstructor
public class CatalogUserData implements UserDataContributor {

    private final MembershipRepository memberships;

    @Override
    public String section() {
        return "groupMemberships";
    }

    @Override
    public Object export(UUID userId) {
        return memberships.findByUserId(userId).stream()
                .map(m -> m.getGroup().getName() + " (nuo " + m.getJoinedAt() + ")")
                .toList();
    }

    @Override
    public void erase(UUID userId) {
        memberships.deleteByUserId(userId);
    }
}
