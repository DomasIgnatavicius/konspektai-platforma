package lt.vgtu.konspektai.account.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.account.dto.AccountDtoMapper;
import lt.vgtu.konspektai.account.dto.CurrentUserResponse;
import lt.vgtu.konspektai.account.dto.EmailRequest;
import lt.vgtu.konspektai.account.dto.LoginRequest;
import lt.vgtu.konspektai.account.dto.MeResponse;
import lt.vgtu.konspektai.account.dto.RegisterRequest;
import lt.vgtu.konspektai.account.dto.TokenRequest;
import lt.vgtu.konspektai.account.service.AccountService;
import lt.vgtu.konspektai.shared.BusinessException;
import lt.vgtu.konspektai.shared.CurrentUser;
import lt.vgtu.konspektai.shared.UserPrincipal;
import lt.vgtu.konspektai.shared.dto.MessageResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Registracija, prisijungimas, el. pašto patvirtinimas ir slaptažodžio atkūrimas (PA1, PA2). */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthApiController {

    private final AccountService accountService;
    private final AccountDtoMapper mapper;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    @GetMapping("/me")
    public CurrentUserResponse me() {
        return new CurrentUserResponse(CurrentUser.find().map(mapper::toResponse).orElse(null));
    }

    @PostMapping("/login")
    public MeResponse login(@RequestBody LoginRequest body, HttpServletRequest request, HttpServletResponse response) {
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                    body.email() == null ? "" : body.email().trim().toLowerCase(), body.password() == null ? "" : body.password()));
        } catch (LockedException e) {
            throw new BusinessException("Jūsų paskyra užblokuota. Kreipkitės į administratorių.");
        } catch (DisabledException e) {
            throw new BusinessException("El. pašto adresas dar nepatvirtintas. Patikrinkite savo paštą.", "EMAIL_NOT_VERIFIED");
        } catch (AuthenticationException e) {
            throw new BusinessException("Neteisingas el. pašto adresas arba slaptažodis.");
        }
        request.getSession(true);
        request.changeSessionId(); // apsauga nuo sesijos fiksavimo
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        return mapper.toResponse((UserPrincipal) auth.getPrincipal());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, SecurityContextHolder.getContext().getAuthentication());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/register")
    public MessageResponse register(@RequestBody RegisterRequest body) {
        accountService.register(body.email(), body.displayName(), body.password(), body.programId());
        return new MessageResponse("Patvirtinkite el. pašto adresą – nuoroda išsiųsta adresu "
                + body.email().trim().toLowerCase() + ".");
    }

    @PostMapping("/verify")
    public MessageResponse verify(@RequestBody TokenRequest body) {
        accountService.verifyEmail(body.token());
        return new MessageResponse("El. pašto adresas patvirtintas – galite prisijungti.");
    }

    /** Naujas patvirtinimo laiškas; atsakymas nepriklauso nuo to, ar adresas užregistruotas. */
    @PostMapping("/verify/resend")
    public MessageResponse resendVerification(@RequestBody EmailRequest body) {
        accountService.resendVerification(body.email());
        return new MessageResponse("Jei paskyra dar nepatvirtinta, išsiuntėme naują patvirtinimo nuorodą.");
    }

    @PostMapping("/password/forgot")
    public MessageResponse forgot(@RequestBody TokenRequest body) {
        accountService.requestPasswordReset(body.email());
        return new MessageResponse("Jei paskyra su šiuo adresu egzistuoja, išsiuntėme slaptažodžio atkūrimo nuorodą.");
    }

    @PostMapping("/password/reset")
    public MessageResponse reset(@RequestBody TokenRequest body) {
        accountService.resetPassword(body.token(), body.password());
        return new MessageResponse("Slaptažodis pakeistas – prisijunkite naujuoju slaptažodžiu.");
    }


}
