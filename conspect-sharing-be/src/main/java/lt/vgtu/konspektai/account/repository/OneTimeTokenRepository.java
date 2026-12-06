package lt.vgtu.konspektai.account.repository;

import java.util.Optional;
import java.util.UUID;

import lt.vgtu.konspektai.account.domain.TokenPurpose;
import lt.vgtu.konspektai.account.entity.OneTimeTokenEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OneTimeTokenRepository extends JpaRepository<OneTimeTokenEntity, UUID> {

    Optional<OneTimeTokenEntity> findByTokenHashAndPurpose(String tokenHash, TokenPurpose purpose);

    void deleteByUserId(UUID userId);
}
