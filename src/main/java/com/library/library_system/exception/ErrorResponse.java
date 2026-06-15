package com.library.library_system.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardowe JSONowe ciało odpowiedzi dla wszystkich błędów w API.
 *
 * <p><b>Struktura:</b>
 * <ul>
 *   <li>{@code status} — kod HTTP (np. 400, 409, 500).</li>
 *   <li>{@code error} — krótka etykieta (np. "Bad Request", "Conflict").</li>
 *   <li>{@code message} — czytelny opis błędu (np. "Nie znaleziono książki o ID: 999").</li>
 *   <li>{@code timestamp} — kiedy błąd wystąpił (ISO 8601).</li>
 *   <li>{@code fieldErrors} — mapa pole → błąd walidacji (tylko dla {@code @Valid} failures, inaczej null).</li>
 * </ul>
 *
 * <p><b>Przykład — błąd walidacji:</b>
 * <pre>{@code
 * {
 *   "status": 400,
 *   "error": "Validation Failed",
 *   "message": "Jedno lub więcej pól jest nieprawidłowych.",
 *   "timestamp": "2026-06-14T20:30:00",
 *   "fieldErrors": {
 *     "title": "Tytuł nie może być pusty",
 *     "isbn": "ISBN musi mieć od 10 do 13 znaków"
 *   }
 * }
 * }</pre>
 *
 * <p><b>Przykład — błąd biznesowy:</b>
 * <pre>{@code
 * {
 *   "status": 409,
 *   "error": "Conflict",
 *   "message": "Ta książka jest obecnie wypożyczona przez kogoś innego.",
 *   "timestamp": "2026-06-14T20:31:00",
 *   "fieldErrors": null
 * }
 * }</pre>
 *
 * <p>Implementacja jako Java 21 record — niezmienny, automatycznie generuje
 * konstruktor, gettery, equals, hashCode i toString.
 *
 * <p>Dwa dodatkowe konstruktory upraszczają tworzenie:
 * <ul>
 *   <li>3-argumentowy: bez fieldErrors (dla błędów biznesowych).</li>
 *   <li>4-argumentowy: z fieldErrors (dla błędów walidacji).</li>
 * </ul>
 * Oba automatycznie ustawiają {@code timestamp = LocalDateTime.now()}.
 *
 * @see GlobalExceptionHandler
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        Map<String, String> fieldErrors
) {
    /**
     * Konstruktor dla błędów bez walidacji pól (biznesowe, autoryzacyjne).
     */
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, LocalDateTime.now(), null);
    }

    /**
     * Konstruktor dla błędów walidacji — zawiera mapę pole → komunikat błędu.
     */
    public ErrorResponse(int status, String error, String message, Map<String, String> fieldErrors) {
        this(status, error, message, LocalDateTime.now(), fieldErrors);
    }
}