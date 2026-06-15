package com.library.library_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Główna konfiguracja Spring Security dla całej aplikacji.
 *
 * <p>Co robi:
 * <ul>
 *   <li>Wyłącza CSRF — REST API nie używa ciasteczek, więc CSRF niepotrzebne.</li>
 *   <li>Ustawia sesje jako STATELESS — każdy request musi zawierać token JWT,
 *       serwer nie przechowuje stanu sesji między żądaniami.</li>
 *   <li>Definiuje reguły dostępu — co może zrobić gość, user, admin (patrz niżej).</li>
 *   <li>Dodaje {@link JwtAuthenticationFilter} PRZED domyślnym filtrem Springa —
 *       filtr wyciąga token z nagłówka Authorization i ustawia użytkownika w kontekście.</li>
 *   <li>Udostępnia {@link PasswordEncoder} (BCrypt) do hashowania haseł.</li>
 *   <li>Udostępnia {@link AuthenticationManager} — używany ręcznie w {@code AuthService.login()}
 *       do zweryfikowania emaila i hasła przy logowaniu.</li>
 * </ul>
 *
 * <p><b>Kolejność reguł ma znaczenie!</b> Spring Security stosuje pierwszą pasującą.
 * Dlatego GET na /api/books/** jest permitAll (linia 40), a dopiero potem
 * ogólne /api/books/** jest hasRole("ADMIN") (linia 41) — GET jest złapany wcześniej
 * i przepuszczony dla wszystkich, a POST/PUT/PATCH/DELETE spadają do reguły ADMIN.
 *
 * <h3>Mapowanie ról:</h3>
 * <pre>
 * GOŚĆ (niezalogowany):
 *   - GET  /api/books/**, /api/authors/**, /api/tags/**  → permitAll
 *   - POST /api/auth/register, /api/auth/login           → permitAll
 *   - Swagger UI i OpenAPI docs                          → permitAll
 *   - wszystko inne                                       → 403
 *
 * USER (zalogowany, rola USER):
 *   - wszystko co gość
 *   - /api/borrows/** (wypożyczanie, zwrot, lista)       → authenticated
 *
 * ADMIN (zalogowany, rola ADMIN):
 *   - wszystko co user
 *   - POST/PUT/PATCH/DELETE na books, authors, tags      → hasRole("ADMIN")
 * </pre>
 *
 * @see JwtAuthenticationFilter
 * @see com.library.library_system.service.AuthService
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Filtr JWT wstrzykiwany przez konstruktor — przetwarza token przed każdym requestem
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Główny łańcuch filtrów bezpieczeństwa.
     * Tutaj definiujemy WSZYSTKIE reguły dostępu do endpointów.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF: wyłączony, bo używamy tokenów JWT zamiast ciasteczek sesyjnych
                .csrf(csrf -> csrf.disable())

                // REGUŁY DOSTĘPU — pierwszeństwo ma pierwsza pasująca reguła
                .authorizeHttpRequests(auth -> auth
                        // GOŚĆ: przeglądanie książek, autorów, tagów (tylko GET)
                        .requestMatchers(HttpMethod.GET, "/api/books/**", "/api/authors/**", "/api/tags/**").permitAll()
                        // ADMIN: tworzenie, edycja, usuwanie książek, autorów, tagów (POST/PUT/PATCH/DELETE)
                        .requestMatchers("/api/books/**", "/api/authors/**", "/api/tags/**").hasRole("ADMIN")
                        // GOŚĆ: rejestracja i logowanie
                        .requestMatchers("/api/auth/**").permitAll()
                        // GOŚĆ: dokumentacja Swagger/OpenAPI
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        // USER/ADMIN: wypożyczenia (wymaga zalogowania)
                        .requestMatchers("/api/borrows/**").authenticated()
                        // wszystko inne też wymaga zalogowania
                        .anyRequest().authenticated()
                )

                // SESJE: bezstanowe — każdy request musi zawierać token JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // FILTR JWT: dodajemy NASZ filtr przed domyślnym filtrem logowania Springa
                // Dzięki temu token jest sprawdzany ZANIM Spring podejmie decyzję o dostępie
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Koder haseł — BCrypt z solą (10 rund).
     * Używany przy rejestracji (hashowanie przed zapisem do bazy)
     * i przy logowaniu (AuthenticationManager porównuje hashe).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager — menedżer uwierzytelniania.
     * Wyciągamy go z konfiguracji Springa i wystawiamy jako Bean,
     * żeby AuthService.login() mógł ręcznie wywołać authenticate().
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}