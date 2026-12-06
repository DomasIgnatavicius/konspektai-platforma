package lt.vgtu.konspektai.account.dto;

import java.util.List;

import lt.vgtu.konspektai.account.domain.Profile;
import lt.vgtu.konspektai.account.domain.UserAccount;
import lt.vgtu.konspektai.shared.UserPrincipal;

import org.mapstruct.Mapper;

/** Domeno modeliai → API atsakymai. */
@Mapper
public interface AccountDtoMapper {

    MeResponse toResponse(UserPrincipal principal);

    ProfileResponse toResponse(Profile profile);

    List<UserResponse> toUserResponses(List<UserAccount> users);
}
