package com.library.library_system.service;

import com.library.library_system.dto.LoginRequest;
import com.library.library_system.dto.LoginResponse;
import com.library.library_system.dto.RegisterRequest;
import com.library.library_system.dto.RegisterResponse;
import com.library.library_system.entity.User;
import com.library.library_system.enums.Role;
import com.library.library_system.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Obsługa rejestracji i logowania użytkowników.
 *
 * <h3>Flow rejestracji ({@link #register(RegisterRequest)})</h3>
 * <ol>
 *     <li>Sprawdzamy unikalność emaila — rzucamy {@link IllegalArgumentException}
 *         jeśli użytkownik o podanym emailu już istnieje.</li>
 *     <li>Tworzymy nową encję {@link User} z podanym imieniem i emailem,
 *         przypisujemy domyślną rolę {@link Role#USER} i hashowanie BCrypt
 *         hasła przez {@link PasswordEncoder}.</li>
 *     <li>Zapisujemy użytkownika do bazy przez {@link UserRepository#save}.</li>
 *     <li>Zwracamy DTO {@link RegisterResponse} zawierające id, imię, email
 *         i rolę zapisanego użytkownika.</li>
 * </ol>
 *
 * <h3>Flow logowania ({@link #login(LoginRequest)})</h3>
 * <ol>
 *     <li>Wywołujemy {@link AuthenticationManager#authenticate} z
 *         {@link UsernamePasswordAuthenticationToken} zbudowanym z podanego
 *         emaila i hasła. To jest <strong>celowo efektująca</strong>
 *         operacja — bramka uwierzytelniająca: jeśli dane są niepoprawne,
 *         {@code DaoAuthenticationProvider} Spring Security rzuca
 *         {@code AuthenticationException} (typowo
 *         {@code BadCredentialsException} lub {@code DisabledException}),
 *         którą {@code GlobalExceptionHandler} przechwytuje i zamienia na
 *         HTTP 401 Unauthorized. Bez tego sprawdzenia złe hasło przeszłoby
 *         niezauważone aż do późniejszych lookupów (które weryfikują tylko
 *         istnienie, nie dane uwierzytelniające).</li>
 *     <li>Pobieramy potwierdzonego użytkownika po emailu, aby uzyskać jego
 *         {@link Role} do odpowiedzi.</li>
 *     <li>Delegujemy do {@link JwtService#generateToken(String)} aby utworzyć
 *         podpisany JWT z emailem użytkownika jako subject — token ważny 24h.</li>
 *     <li>Zwracamy DTO {@link LoginResponse} zawierające token JWT, email
 *         użytkownika i nazwę roli.</li>
 * </ol>
 *
 * <h3>Granice transakcji</h3>
 * Tylko {@link #register(RegisterRequest)} ma adnotację
 * {@link Transactional @Transactional}, ponieważ wykonuje zapis do bazy
 * ({@code userRepository.save}). {@link #login(LoginRequest)} jest tylko
 * odczytem z perspektywy aplikacji — {@code authenticationManager.authenticate()}
 * wewnętrznie odczytuje z bazy przez serwis user-details Spring Security,
 * ale nie wykonuje zapisów, a późniejsze {@code jwtService.generateToken()}
 * działa wyłącznie w pamięci.
 */
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Rejestruje nowe konto użytkownika.
     *
     * <h4>Kroki</h4>
     * <ol>
     *     <li>Sprawdzamy czy email już istnieje — jeśli tak, rzucamy
     *         {@link IllegalArgumentException} z opisowym komunikatem
     *         (przechwytywany przez globalny exception handler i zwracany
     *         jako HTTP 400).</li>
     *     <li>Nowy użytkownik — tworzymy encję {@link User} z podanym imieniem i emailem,
     *         przypisujemy rolę {@link Role#USER} i hashowanie BCrypt
     *         hasła przez {@link PasswordEncoder#encode}.</li>
     *     <li>Zapisujemy encję przez {@link UserRepository#save} i zwracamy
     *         DTO {@link RegisterResponse} z utrwalonymi danymi.</li>
     * </ol>
     *
     * @param request dane rejestracyjne (imię, email, hasło plain-text)
     * @return {@link RegisterResponse} zawierające id, imię, email i rolę
     *         nowo utworzonego użytkownika
     * @throws IllegalArgumentException jeśli email jest już zajęty
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if(userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Użytkownik o podanym adresie e-mail już istnieje.");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(Role.USER);
        user.setPassword(passwordEncoder.encode(request.password()));

        User savedUser = userRepository.save(user);

        return new RegisterResponse(savedUser.getId(), savedUser.getName(),
                savedUser.getEmail(), savedUser.getRole());

    }

    /**
     * Uwierzytelnia użytkownika i zwraca token JWT wraz z danymi konta.
     *
     * <h4>Kroki</h4>
     * <ol>
     *     <li><strong>Bramka uwierzytelniająca:</strong> delegujemy do
     *         {@link AuthenticationManager#authenticate} z
     *         {@link UsernamePasswordAuthenticationToken}. To jest kluczowa
     *         bramka — jeśli para email/hasło jest nieprawidłowa, provider
     *         uwierzytelniania Spring Security rzuca
     *         {@code AuthenticationException} (np.
     *         {@code BadCredentialsException}), która propaguje do
     *         {@code GlobalExceptionHandler}, a ten zwraca HTTP 401.
     *         Samo wywołanie nie zapisuje do bazy; jedynie waliduje dane
     *         względem zakodowanego hasła w tabeli users.</li>
     *     <li><strong>Pobranie użytkownika:</strong> po pomyślnym uwierzytelnieniu
     *         ładujemy encję {@link User} po emailu, aby uzyskać przypisaną
     *         {@link Role} do DTO odpowiedzi.</li>
     *     <li><strong>Generowanie tokena JWT (ważny 24h):</strong> wywołujemy
     *         {@link JwtService#generateToken(String)}, aby utworzyć podpisany,
     *         24-godzinny JWT z emailem użytkownika jako subject claim.</li>
     *     <li><strong>Odpowiedź:</strong> budujemy i zwracamy
     *         {@link LoginResponse} zawierające string JWT, email użytkownika
     *         i nazwę roli (np. {@code "USER"} lub {@code "ADMIN"}).</li>
     * </ol>
     *
     * @param request dane logowania (email, hasło plain-text)
     * @return {@link LoginResponse} z tokenem JWT, emailem i rolą
     * @throws org.springframework.security.core.AuthenticationException jeśli
     *         dane uwierzytelniające są niepoprawne (obsługiwane globalnie → HTTP 401)
     */
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Niepoprawny e-mail lub hasło."));

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(token, user.getEmail(), user.getRole().name());
    }
}
