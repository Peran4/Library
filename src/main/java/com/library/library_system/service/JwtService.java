package com.library.library_system.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Narzędzie JWT oparte na bibliotece JJWT 0.12.x.
 *
 * <h3>Struktura tokena</h3>
 * Każdy token produkowany przez ten serwis ma standardowy format JWT:
 * <strong>{@code header.payload.signature}</strong>.
 * <ul>
 *     <li><strong>Header:</strong> algorytm = {@code HS256} (HMAC-SHA256),
 *         typ tokena = {@code JWT}.</li>
 *     <li><strong>Payload:</strong>
 *         <ul>
 *             <li>{@code sub} (subject) — adres email użytkownika.</li>
 *             <li>{@code iat} (issued at) — bieżący timestamp w milisekundach.</li>
 *             <li>{@code exp} (expiration) — 24 godziny od wystawienia
 *                 ({@code 86_400_000 ms}).</li>
 *         </ul>
 *     </li>
 *     <li><strong>Sygnatura:</strong> HMAC-SHA256 headera i payloadu,
 *         obliczona z użyciem zakodowanego na sztywno klucza.
 *         <strong>Uwaga:</strong> klucz jest zakodowany na sztywno tylko
 *         dla wygody programistycznej (dev only); na produkcji powinien być wyniesiony
 *         do {@code application.yaml} (np. {@code jwt.secret}) i wstrzykiwany
 *         przez {@code @Value}.</li>
 * </ul>
 *
 * <h3>Cykl życia tokena</h3>
 * <ol>
 *     <li>{@link #generateToken(String)} — wystawiany przy logowaniu, zwracany
 *         w {@code LoginResponse}.</li>
 *     <li>{@link #extractEmail(String)} — wywoływany przez filtr JWT przy każdym
 *         requeście w celu identyfikacji wywołującego.</li>
 *     <li>{@link #isTokenValid(String, String)} — wywoływany przez filtr JWT do
 *         decydowania czy zaakceptować czy odrzucić request.</li>
 *     <li>{@link #isTokenExpired(String)} — wewnętrzne sprawdzenie używane przez
 *         {@code isTokenValid}. Zwraca {@code true} dla przeterminowanych tokenów
 *         oraz dla każdego tokena, którego nie da się sparsować (traktując
 *         uszkodzone/zniekształcone tokeny jako efektywnie przeterminowane).</li>
 * </ol>
 *
 * <h3>Strategia obsługi wyjątków</h3>
 * Wszystkie publiczne metody parsujące przechwytują {@link JwtException}
 * bezpiecznie:
 * {@link #extractEmail} zwraca {@code null} przy każdej awarii;
 * {@link #isTokenValid} zwraca {@code false} przy każdej awarii;
 * {@link #isTokenExpired} zwraca {@code true} przy każdej awarii.
 * To defensywne podejście zapewnia, że filtr JWT nigdy nie crashuje z powodu
 * zniekształconego tokena wysłanego przez klienta.
 */
@Service
public class JwtService {
    private final String secretKey = "KpLMeisVQjx1cS766uLrdmF60tIJRzfH";
    private final long jwtExpiration = 86400000;

    /**
     * Generuje podpisany token JWT dla podanego emaila.
     *
     * <p>Token zawiera:
     * <ul>
     *     <li>{@code sub} — {@code email}</li>
     *     <li>{@code iat} — bieżący czas systemowy w milisekundach</li>
     *     <li>{@code exp} — 24 godziny ({@code 86_400_000 ms}) po {@code iat}</li>
     * </ul>
     * Podpisany kluczem HMAC-SHA256 wyprowadzonym z sekretnego stringa.</p>
     *
     * @param email adres email użytkownika do osadzenia jako subject JWT
     * @return zwarty, URL-safe string JWT
     */
    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey())
                .compact();
    }

    /**
     * Wyprowadza klucz {@code HMAC-SHA256} z zakodowanego na sztywno sekretnego stringa.
     *
     * @return {@link SecretKey} gotowy do użycia z
     *         {@code Jwts.builder().signWith()} i
     *         {@code Jwts.parser().verifyWith()}
     */
    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Wyciąga subject (email) z tokena JWT.
     *
     * <p>Parsuje token używając współdzielonego klucza podpisującego. Jeśli token
     * jest przeterminowany, ma nieprawidłową sygnaturę, jest zniekształcony lub
     * wyzwala jakikolwiek inny {@link JwtException}, metoda zwraca {@code null}
     * zamiast propagować wyjątek.</p>
     *
     * @param token zwarty string JWT do sparsowania
     * @return email (subject claim) osadzony w tokenie lub {@code null}
     *         jeśli token jest nieprawidłowy lub przeterminowany
     */
    public String extractEmail(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
        } catch (JwtException e) {
            return null;
        }
    }

    /**
     * Waliduje token JWT względem znanego emaila.
     *
     * <p>Token jest uznawany za ważny gdy:
     * <ol>
     *     <li>Da się go sparsować (nie jest zniekształcony, sygnatura pasuje).</li>
     *     <li>Wyciągnięty subject jest równy oczekiwanemu {@code email}.</li>
     *     <li>Token nie wygasł.</li>
     * </ol>
     * Każda awaria — błąd parsowania, niezgodność emaila, wygaśnięcie — zwraca
     * {@code false}. Zewnętrzny {@code try/catch} przechwytuje niespodziewane
     * wyjątki runtime jako zabezpieczenie.</p>
     *
     * @param token zwarty string JWT do walidacji
     * @param email oczekiwany email (typowo z kontekstu bezpieczeństwa
     *              zalogowanego użytkownika)
     * @return {@code true} jeśli token jest poprawnie zbudowany, pasuje do emaila
     *         i nie wygasł; {@code false} w przeciwnym razie
     */
    public boolean isTokenValid(String token, String email) {
        try {
            final String extractedEmail = extractEmail(token);
            if (extractedEmail == null) return false;
            return extractedEmail.equals(email) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Sprawdza czy token JWT wygasł.
     *
     * <p>Próbuje sparsować token i wyciągnąć claim {@code exp}.
     * Zwraca {@code true} w trzech scenariuszach:</p>
     * <ul>
     *     <li>Token jest strukturalnie poprawny, ale timestamp wygaśnięcia
     *         jest przed bieżącym czasem.</li>
     *     <li>Token wyzwala {@link ExpiredJwtException} — JJWT rzuca
     *         ten konkretny wyjątek gdy token można sparsować, ale claim
     *         {@code exp} jest w przeszłości, więc przechwycenie go i zwrócenie
     *         {@code true} bezpośrednio jest wydajniejsze niż ponowne parsowanie.</li>
     *     <li>Każdy inny {@link JwtException} (zła sygnatura, zniekształcony)
     *         również skutkuje {@code true}, ponieważ nieparsowalny token powinien
     *         być traktowany jako nieprawidłowy (a więc "przeterminowany" dla
     *         praktycznych celów) przez wywołującego.</li>
     * </ul>
     *
     * @param token zwarty string JWT do sprawdzenia
     * @return {@code true} jeśli token wygasł lub nie da się sparsować;
     *         {@code false} tylko jeśli token jest ważny i data wygaśnięcia
     *         jest wciąż w przyszłości
     */
    private boolean isTokenExpired(String token) {
        try {
            Date expiration = Jwts.parser()
                    .verifyWith(getSignInKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            return true;
        }
    }
}
