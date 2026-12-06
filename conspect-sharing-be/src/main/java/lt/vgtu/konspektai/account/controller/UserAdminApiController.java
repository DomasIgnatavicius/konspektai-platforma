package lt.vgtu.konspektai.account.controller;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.account.dto.AccountDtoMapper;
import lt.vgtu.konspektai.account.dto.ReasonRequest;
import lt.vgtu.konspektai.account.dto.UserResponse;
import lt.vgtu.konspektai.account.service.AccountService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Vartotojų administravimas (14FR). */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserAdminApiController {

    private final AccountService accountService;
    private final AccountDtoMapper mapper;

    @GetMapping
    public List<UserResponse> users() {
        return mapper.toUserResponses(accountService.listUsers());
    }

    @PostMapping("/{id}/block")
    public MessageResponse block(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id,
                                     @RequestBody(required = false) ReasonRequest body) {
        accountService.setBlocked(me, id, true, body == null ? null : body.reason());
        return new MessageResponse("Paskyra užblokuota.");
    }

    @PostMapping("/{id}/unblock")
    public MessageResponse unblock(@AuthenticationPrincipal UserPrincipal me, @PathVariable UUID id) {
        accountService.setBlocked(me, id, false, null);
        return new MessageResponse("Paskyra atblokuota.");
    }

}
