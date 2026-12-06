package lt.vgtu.konspektai.account.entity;

import java.util.List;

import lt.vgtu.konspektai.account.domain.UserAccount;
import lt.vgtu.konspektai.account.domain.UserSummary;
import lt.vgtu.konspektai.shared.UserPrincipal;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Paskyros esybė → domeno modeliai ir saugumo tapatybė. */
@Mapper
public interface AccountEntityMapper {

    UserAccount toDomain(UserAccountEntity entity);

    List<UserAccount> toDomain(List<UserAccountEntity> entities);

    @Mapping(target = "active", expression = "java(entity.getStatus() == lt.vgtu.konspektai.account.domain.AccountStatus.ACTIVE)")
    UserSummary toSummary(UserAccountEntity entity);

    /** Nepatvirtinta paskyra – „disabled“, užblokuota – „locked“ (14FR). */
    @Mapping(target = "active", expression = "java(entity.getStatus() != lt.vgtu.konspektai.account.domain.AccountStatus.PENDING)")
    @Mapping(target = "blocked", expression = "java(entity.getStatus() == lt.vgtu.konspektai.account.domain.AccountStatus.BLOCKED)")
    UserPrincipal toPrincipal(UserAccountEntity entity);
}
