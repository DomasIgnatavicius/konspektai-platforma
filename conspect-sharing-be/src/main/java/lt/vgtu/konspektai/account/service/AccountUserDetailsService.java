package lt.vgtu.konspektai.account.service;

import lombok.RequiredArgsConstructor;
import lt.vgtu.konspektai.account.domain.AccountStatus;
import lt.vgtu.konspektai.account.entity.AccountEntityMapper;
import lt.vgtu.konspektai.account.repository.UserAccountRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Prisijungimas el. paštu ir slaptažodžiu. Nepatvirtinta paskyra – „disabled“,
 * užblokuota – „locked“ (14FR), ištrinta – neegzistuoja.
 */
@Service
@RequiredArgsConstructor
public class AccountUserDetailsService implements UserDetailsService {

    private final UserAccountRepository users;
    private final AccountEntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(email == null ? "" : email.trim().toLowerCase())
                .filter(u -> u.getStatus() != AccountStatus.DELETED)
                .map(mapper::toPrincipal)
                .orElseThrow(() -> new UsernameNotFoundException("Vartotojas nerastas"));
    }
}
