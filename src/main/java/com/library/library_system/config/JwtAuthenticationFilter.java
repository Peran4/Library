package com.library.library_system.config;

import com.library.library_system.service.CustomUserDetailsService;
import com.library.library_system.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * Filtr JWT — wywoływany RAZ na każdy request HTTP.
 *
 * <p><b>Jak działa:</b>
 * <ol>
 *   <li>Sprawdza czy request ma nagłówek {@code Authorization: Bearer <token>}.</li>
 *   <li>Jeśli nie ma — puszcza request dalej (niezalogowany gość).</li>
 *   <li>Jeśli jest — wyciąga token, odczytuje z niego email użytkownika.</li>
 *   <li>Sprawdza czy token jest ważny (podpis + data ważności).</li>
 *   <li>Jeśli token OK — ładuje użytkownika z bazy, tworzy obiekt
 *       {@link UsernamePasswordAuthenticationToken} i wstawia go do
 *       {@link SecurityContextHolder}.</li>
 *   <li>Od tego momentu Spring Security wie, że użytkownik jest zalogowany —
 *       kontrolery mogą używać {@code Principal} do pobrania emaila,
 *       a adnotacje {@code @PreAuthorize/hasRole} działają poprawnie.</li>
 * </ol>
 *
 * <p><b>Dlaczego {@code OncePerRequestFilter}:</b>
 * Gwarantuje, że filtr wykona się dokładnie raz na request,
 * nawet jeśli w trakcie przetwarzania jest forward/include.
 *
 * <p><b>Dlaczego {@code @Component}:</b>
 * Dzięki temu Spring automatycznie tworzy instancję i wstrzykuje ją
 * do {@link SecurityConfig}, który dodaje filtr do łańcucha.
 *
 * @see JwtService
 * @see CustomUserDetailsService
 * @see SecurityConfig
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Serwis do operacji na tokenach JWT (generowanie, walidacja, wyciąganie emaila)
    private final JwtService jwtService;

    // Serwis ładujący użytkownika z bazy na podstawie emaila
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Główna logika filtru — wykonuje się dla każdego requestu HTTP.
     *
     * @param request      obiekt requestu HTTP
     * @param response     obiekt odpowiedzi HTTP
     * @param filterChain  łańcuch filtrów — wołamy {@code doFilter} żeby puścić request dalej
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Krok 1: Pobieramy nagłówek Authorization
        final String authHeader = request.getHeader("Authorization");

        // Krok 2: Jeśli brak nagłówka lub nie zaczyna się od "Bearer " — to nie nasz request.
        // Puszczamy dalej bez autoryzacji (użytkownik będzie traktowany jako gość).
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Krok 3: Wyciągamy token (pomijamy "Bearer " — 7 znaków)
            final String jwt = authHeader.substring(7);

            // Krok 4: Odczytujemy email z tokena (jeśli token nieważny — extractEmail zwróci null)
            final String userEmail = jwtService.extractEmail(jwt);

            // Krok 5: Jeśli email odczytany i użytkownik nie jest jeszcze zalogowany w tym requeście
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Krok 6: Ładujemy pełne dane użytkownika z bazy
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // Krok 7: Walidacja tokena — sprawdzamy czy nie wygasł i czy email się zgadza
                if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {

                    // Krok 8: Tworzymy token autoryzacyjny Spring Security
                    // Parametry: principal (użytkownik), credentials (null — już mamy token),
                    //            authorities (lista ról z UserDetails)
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    // Krok 9: Dodajemy szczegóły requestu (IP, sesja itp.)
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Krok 10: Wstawiamy token do kontekstu bezpieczeństwa
                    // Od tego momentu Spring Security widzi użytkownika jako zalogowanego
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Nieprawidłowy token (wygasły, zły podpis, sfałszowany) —
            // nie ustawiamy autoryzacji, request leci dalej jako gość.
            // Bez tego try-catch każdy błąd parsowania JWT kończyłby się 500.
        }

        // Krok 11: Zawsze puść request dalej — z autoryzacją lub bez
        filterChain.doFilter(request, response);
    }
}