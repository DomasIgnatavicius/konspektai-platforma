package lt.vgtu.konspektai.account.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.account.dto.AccountDtoMapper;
import lt.vgtu.konspektai.account.dto.MeResponse;
import lt.vgtu.konspektai.account.dto.PasswordRequest;
import lt.vgtu.konspektai.account.dto.ProfileRequest;
import lt.vgtu.konspektai.account.dto.ProfileResponse;
import lt.vgtu.konspektai.account.service.AccountDataService;
import lt.vgtu.konspektai.account.service.AccountService;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Paskyros duomenys, slaptažodžio keitimas, duomenų eksportas ir paskyros ištrynimas (U3–U7, 12NFR). */
@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class ProfileApiController {

    private final AccountService accountService;
    private final AccountDataService accountDataService;
    private final AccountDtoMapper mapper;
    private final JsonMapper jsonMapper;

    @GetMapping
    public ProfileResponse profile(@AuthenticationPrincipal UserPrincipal me) {
        return mapper.toResponse(accountService.profile(me.id()));
    }

    @PutMapping("/profile")
    public MeResponse updateProfile(@AuthenticationPrincipal UserPrincipal me, @RequestBody ProfileRequest body,
                            HttpServletRequest request, HttpServletResponse response) {
        UserPrincipal updated = accountService.updateProfile(me.id(), body.displayName(), body.timezone(), body.programId());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(updated, null, updated.getAuthorities()));
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);
        return mapper.toResponse(updated);
    }

    @PostMapping("/password")
    public MessageResponse changePassword(@AuthenticationPrincipal UserPrincipal me, @RequestBody PasswordRequest body) {
        accountService.changePassword(me.id(), body.currentPassword(), body.newPassword());
        return new MessageResponse("Slaptažodis pakeistas.");
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal UserPrincipal me) {
        byte[] json = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(accountDataService.export(me.id()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"mano-duomenys.json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal me, @RequestBody PasswordRequest body,
                                       HttpServletRequest request, HttpServletResponse response) {
        accountDataService.deleteAccount(me.id(), body.currentPassword());
        new SecurityContextLogoutHandler().logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        return ResponseEntity.noContent().build();
    }

}
