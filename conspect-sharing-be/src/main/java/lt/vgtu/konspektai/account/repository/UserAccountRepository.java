package lt.vgtu.konspektai.account.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.account.entity.UserAccountEntity;
import lt.vgtu.konspektai.shared.Role;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccountEntity, UUID> {

    Optional<UserAccountEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<UserAccountEntity> findAllByStatusNotOrderByCreatedAtDesc(AccountStatus status);
}
