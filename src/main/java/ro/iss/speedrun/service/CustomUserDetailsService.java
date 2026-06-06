package ro.iss.speedrun.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import ro.iss.speedrun.domain.Utilizator;
import ro.iss.speedrun.repository.UtilizatorRepository;

import java.util.List;

/**
 * Strat: Business Logic / Security.
 * Implementeaza interfata Spring Security pentru autentificarea
 * utilizatorilor din baza de date PostgreSQL.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilizatorRepository utilizatorRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilizator utilizator = utilizatorRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilizatorul '" + username + "' nu a fost gasit."));

        return User.builder()
                .username(utilizator.getUsername())
                .password(utilizator.getParolaHash())
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_" + utilizator.getRol().name())
                ))
                .build();
    }
}
