package com.library.library_system.service;

import com.library.library_system.entity.User;
import com.library.library_system.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementacja {@link UserDetailsService} Spring Security, która ładuje dane
 * użytkownika z bazy danych używając emaila jako nazwy użytkownika.
 *
 * <p>{@link #loadUserByUsername(String)} otrzymuje email (traktujemy email jako
 * "username" w terminologii Spring Security), pobiera odpowiadającą encję
 * {@link User} z bazy i mapuje ją na obiekt Spring Security
 * {@link org.springframework.security.core.userdetails.User} przez wzorzec
 * builder:
 * <ul>
 *   <li><b>username</b> — adres email użytkownika</li>
 *   <li><b>password</b> — przechowywany hash BCrypt (surowy hash z bazy;
 *       {@code AuthenticationManager} Spring Security obsługuje porównanie
 *       hasła automatycznie przez skonfigurowany {@code PasswordEncoder})</li>
 *   <li><b>authorities</b> — pojedynczy {@link SimpleGrantedAuthority} z
 *       prefiksem {@code "ROLE_"} i nazwą roli (np. {@code ROLE_USER},
 *       {@code ROLE_ADMIN}). Prefiks {@code ROLE_} jest wymagany przez
 *       metodę {@code hasRole()} Spring Security i sprawdzenia autoryzacji
 *       oparte na rolach.</li>
 * </ul>
 *
 * <p><b>Używany przez:</b>
 * <ul>
 *   <li>{@code JwtAuthenticationFilter} — do załadowania uwierzytelnionego
 *       użytkownika z subjectu tokena (email) przy każdym requeście</li>
 *   <li>{@code AuthenticationManager} — podczas procesu logowania/uwierzytelniania
 *       do weryfikacji danych względem bazy danych</li>
 * </ul>
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Ładuje użytkownika z bazy po emailu (używanym jako username w Spring Security).
     *
     * <p>Budujemy obiekt {@link UserDetails}: email jako username, hash BCrypt jako
     * password, rola z prefiksem ROLE_.</p>
     *
     * @param email adres email użytkownika służący jako username
     * @return w pełni wypełniony obiekt {@link UserDetails} Spring Security
     * @throws UsernameNotFoundException jeśli użytkownik o podanym emailu nie istnieje
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(()
                -> new UsernameNotFoundException("Nie znaleziono użytkownika o e-mailu: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .build();
    }
}
