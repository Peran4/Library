package com.library.library_system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Globalny handler wyjątków dla całej aplikacji.
 *
 * <p><b>Jak działa:</b>
 * {@code @RestControllerAdvice} przechwytuje wyjątki wyrzucone przez KAŻDY kontroler.
 * Zamiast domyślnego stacktrace'a w HTML (lub 500 z pustym body),
 * klient dostaje ustrukturyzowany JSON {@link ErrorResponse} z odpowiednim kodem HTTP.
 *
 * <p><b>Mapowanie wyjątek → HTTP:</b>
 * <table>
 *   <tr><th>Wybuch</th><th>HTTP</th><th>Kiedy występuje</th></tr>
 *   <tr><td>{@code IllegalArgumentException}</td><td>400 Bad Request</td><td>Nie znaleziono książki, email zajęty, zły zakres dni</td></tr>
 *   <tr><td>{@code MethodArgumentNotValidException}</td><td>400 Bad Request</td><td>Nie przeszła walidacja {@code @Valid} na DTO</td></tr>
 *   <tr><td>{@code AuthenticationException}</td><td>401 Unauthorized</td><td>Zły login lub hasło przy logowaniu</td></tr>
 *   <tr><td>{@code UsernameNotFoundException}</td><td>401 Unauthorized</td><td>Użytkownik nie istnieje (w filtrze JWT)</td></tr>
 *   <tr><td>{@code AccessDeniedException}</td><td>403 Forbidden</td><td>Brak roli ADMIN przy POST/PUT/DELETE</td></tr>
 *   <tr><td>{@code IllegalStateException}</td><td>409 Conflict</td><td>Książka już wypożyczona, już zwrócona, nieaktywna, nie twoja</td></tr>
 *   <tr><td>{@code Exception}</td><td>500 Internal Server Error</td><td>Wszystko inne (catch-all, nie powinno się zdarzać)</td></tr>
 * </table>
 *
 * <p><b>Dlaczego 401 vs 403:</b>
 * <ul>
 *   <li><b>401 Unauthorized</b> — "nie wiemy kim jesteś" (zły token, złe hasło).</li>
 *   <li><b>403 Forbidden</b> — "wiemy kim jesteś, ale nie masz uprawnień" (jesteś USER, a chcesz ADMIN).</li>
 * </ul>
 *
 * <p><b>Dlaczego 409 a nie 400 dla konfliktów stanu:</b>
 * <ul>
 *   <li><b>400 Bad Request</b> — "twoje dane są nieprawidłowe" (zły format, brak pola).</li>
 *   <li><b>409 Conflict</b> — "dane są OK, ale operacja koliduje z aktualnym stanem" (książka już wypożyczona).</li>
 * </ul>
 * Dzięki temu klient (frontend) może rozróżnić błąd walidacji od konfliktu stanu.
 *
 * <p><b>Błędy walidacji {@code @Valid}:</b>
 * Handler {@code handleValidation} zbiera wszystkie błędy pól z {@code BindingResult}
 * i pakuje je w mapę {@code fieldErrors} w {@link ErrorResponse}.
 * Klient dostaje pełną listę: które pola są niepoprawne i dlaczego.
 *
 * <p><b>Bezpieczeństwo catch-all:</b>
 * Handler {@code handleGeneral} (Exception.class) jest ostatnią deską ratunku.
 * NIE zwraca {@code ex.getMessage()} żeby nie wyciekły wrażliwe dane
 * (np. stack trace, nazwy tabel, zapytania SQL).
 *
 * @see ErrorResponse
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Błędy walidacji biznesowej: nie znaleziono rekordu, email zajęty, zły zakres dni.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Konflikty stanu: książka już wypożyczona, już zwrócona, nieaktywna, nie twoja.
     * HTTP 409 zamiast 400 — klient może rozróżnić od błędów walidacji.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Nieudana walidacja {@code @Valid} na DTO — zbiera błędy wszystkich pól.
     * <p>Przykład: przy tworzeniu książki bez tytułu i ze złym ISBN,
     * odpowiedź zawiera mapę: {@code {"title": "...", "isbn": "..."}}.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                "Jedno lub więcej pól jest nieprawidłowych.",
                fieldErrors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Użytkownik nie istnieje w bazie — 401.
     * Występuje gdy JWT zawiera email, którego nie ma w bazie
     * (np. konto zostało usunięte po wygenerowaniu tokena).
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(UsernameNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Brak uprawnień — użytkownik jest zalogowany, ale nie ma odpowiedniej roli.
     * Np. USER próbuje usunąć książkę (wymaga ADMIN).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "Forbidden",
                "Nie masz uprawnień do wykonania tej operacji."
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    /**
     * Błędne dane logowania — zły email lub hasło.
     * Rzucane przez {@code AuthenticationManager.authenticate()}.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Nieprawidłowe dane logowania."
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Catch-all — nieoczekiwany błąd serwera.
     * <p>Nie zwraca {@code ex.getMessage()} ze względów bezpieczeństwa
     * (żeby nie wyciekły stack trace, nazwy tabel, zapytania SQL).
     * W produkcji warto dodać logowanie: {@code log.error("Unexpected error", ex)}.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "Wystąpił nieoczekiwany błąd serwera."
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}