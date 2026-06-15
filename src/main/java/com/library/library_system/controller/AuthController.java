package com.library.library_system.controller;

import com.library.library_system.dto.LoginRequest;
import com.library.library_system.dto.LoginResponse;
import com.library.library_system.dto.RegisterRequest;
import com.library.library_system.dto.RegisterResponse;
import com.library.library_system.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller do rejestracji i logowania.
 *
 * <p><b>Przepływ rejestracji:</b>
 * <ol>
 *   <li>Klient wysyła POST /api/auth/register z name, email, password.</li>
 *   <li>{@code @Valid} sprawdza walidację — email musi być poprawny, hasło musi spełniać wzorzec.</li>
 *   <li>{@link AuthService#register} sprawdza czy email nie jest już zajęty.</li>
 *   <li>Tworzy nowego użytkownika z rolą USER, hasło jest BCrypt-hashowane.</li>
 *   <li>Zwraca 201 Created z danymi nowego konta.</li>
 * </ol>
 *
 * <p><b>Przepływ logowania:</b>
 * <ol>
 *   <li>Klient wysyła POST /api/auth/login z email i password.</li>
 *   <li>{@link AuthService#login} wywołuje {@code AuthenticationManager.authenticate()}
 *       — ten sprawdza dane przez {@code CustomUserDetailsService} i {@code PasswordEncoder}.</li>
 *   <li>Jeśli dane poprawne — generowany jest token JWT (ważny 24h)
 *       i zwracany w {@link LoginResponse} razem z emailem i rolą.</li>
 *   <li>Klient zapisuje token i dołącza go do kolejnych requestów
 *       jako nagłówek {@code Authorization: Bearer <token>}.</li>
 * </ol>
 *
 * <p><b>Dostęp:</b> oba endpointy są publiczne ({@code permitAll} w SecurityConfig).
 *
 * @see AuthService
 * @see com.library.library_system.config.SecurityConfig
 * @see com.library.library_system.config.JwtAuthenticationFilter
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Rejestracja i logowanie")
public class AuthController {

    // Serwis autoryzacji — logika rejestracji i logowania
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Rejestracja nowego użytkownika.
     * <p>Każdy zarejestrowany użytkownik domyślnie dostaje rolę USER.
     * Konto ADMIN jest seedowane w bazie przez migrację Flyway.
     *
     * @param request dane rejestracyjne (name, email, password)
     * @return {@link RegisterResponse} z ID, nazwą, emailem i rolą nowego konta
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Rejestracja", description = "Tworzy nowe konto użytkownika z rolą USER")
    @ApiResponse(responseCode = "201", description = "Konto utworzone")
    @ApiResponse(responseCode = "400", description = "E-mail już zajęty lub nieprawidłowe dane")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * Logowanie użytkownika.
     * <p>Weryfikuje email i hasło przez Spring Security AuthenticationManager.
     * Jeśli dane są poprawne — generuje i zwraca token JWT.
     *
     * @param request dane logowania (email, password)
     * @return {@link LoginResponse} zawierający token JWT, email i rolę użytkownika
     */
    @PostMapping("/login")
    @Operation(summary = "Logowanie", description = "Loguje użytkownika i zwraca token JWT")
    @ApiResponse(responseCode = "200", description = "Zalogowano, zwrócony token JWT")
    @ApiResponse(responseCode = "401", description = "Nieprawidłowy e-mail lub hasło")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}