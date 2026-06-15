package com.library.library_system.controller;

import com.library.library_system.dto.BorrowRequest;
import com.library.library_system.dto.BorrowResponse;
import com.library.library_system.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * REST controller do wypożyczania i zwrotu książek.
 *
 * <p><b>Jak pobieramy zalogowanego użytkownika:</b>
 * {@link Principal} jest automatycznie wstrzykiwany przez Springa.
 * {@code principal.getName()} zwraca email użytkownika — został on zapisany
 * w tokenie JWT przez {@link com.library.library_system.service.JwtService#generateToken}
 * i wyciągnięty przez {@link com.library.library_system.config.JwtAuthenticationFilter}.
 *
 * <p><b>Przepływ wypożyczenia</b> (POST /api/borrows):
 * <ol>
 *   <li>Użytkownik podaje {@code bookId} i {@code borrowDays} (3–30 dni).</li>
 *   <li>Serwis sprawdza czy książka jest aktywna i dostępna (AVAILABLE).</li>
 *   <li>Jeśli OK — zmienia status na BORROWED, tworzy rekord Borrow z datami,
 *       wysyła e-mail z potwierdzeniem.</li>
 *   <li>Zwraca 201 Created z danymi wypożyczenia.</li>
 * </ol>
 *
 * <p><b>Przepływ zwrotu</b> (POST /api/borrows/{id}/return):
 * <ol>
 *   <li>Użytkownik podaje ID wypożyczenia.</li>
 *   <li>Serwis sprawdza czy to jego wypożyczenie i czy nie zostało już zwrócone.</li>
 *   <li>Ustawia {@code returnDate = LocalDateTime.now()},
 *       zmienia status książki z powrotem na AVAILABLE.</li>
 *   <li>Zwraca 200 z danymi zakończonego wypożyczenia.</li>
 * </ol>
 *
 * <p><b>Dostęp:</b> wszystkie endpointy wymagają zalogowania ({@code authenticated()}).
 *
 * @see BorrowService
 * @see com.library.library_system.service.BorrowService#borrowBook
 * @see com.library.library_system.service.BorrowService#returnBook
 */
@RestController
@RequestMapping("/api/borrows")
@Tag(name = "Borrows", description = "Wypożyczanie i zwrot książek")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    /**
     * Wypożycza książkę na podaną liczbę dni.
     * <p>Walidacje (w serwisie):
     * <ul>
     *   <li>Książka musi być aktywna ({@code active = true}).</li>
     *   <li>Książka musi mieć status {@code AVAILABLE}.</li>
     *   <li>Czas wypożyczenia: minimum 3 dni, maksimum 30 dni.</li>
     * </ul>
     * Po udanym wypożyczeniu wysyłany jest e-mail z potwierdzeniem i terminem zwrotu.
     *
     * @param request   dane wypożyczenia (bookId, borrowDays)
     * @param principal automatycznie wstrzyknięty przez Springa — zawiera email z JWT
     * @return {@link BorrowResponse} z datą wypożyczenia i terminem zwrotu
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Wypożycz książkę", description = "Wypożycza książkę na podaną liczbę dni (3–30)")
    @ApiResponse(responseCode = "201", description = "Książka wypożyczona")
    @ApiResponse(responseCode = "400", description = "Nieprawidłowe dane lub książka niedostępna")
    @ApiResponse(responseCode = "409", description = "Książka już wypożyczona lub nieaktywna")
    public BorrowResponse borrowBook(@Valid @RequestBody BorrowRequest request, Principal principal) {
        // Pobieramy email zalogowanego użytkownika z kontekstu bezpieczeństwa
        String userEmail = principal.getName();
        return borrowService.borrowBook(request, userEmail);
    }

    /**
     * Zwraca listę aktywnych (niezwróconych) wypożyczeń zalogowanego użytkownika.
     * <p>Przydatne do sprawdzenia co użytkownik ma aktualnie wypożyczone
     * i jakie są terminy zwrotu.
     *
     * @param principal automatycznie wstrzyknięty — email z JWT
     * @return lista {@link BorrowResponse} z aktywnymi wypożyczeniami
     */
    @GetMapping("/my-active")
    @Operation(summary = "Moje wypożyczenia", description = "Zwraca aktywne wypożyczenia zalogowanego użytkownika")
    public List<BorrowResponse> getMyActiveBorrows(Principal principal) {
        String userEmail = principal.getName();
        return borrowService.getMyActiveBorrows(userEmail);
    }

    /**
     * Zwraca wypożyczoną książkę — ustawia datę zwrotu i zmienia status książki na AVAILABLE.
     * <p>Walidacje (w serwisie):
     * <ul>
     *   <li>Wypożyczenie musi należeć do zalogowanego użytkownika.</li>
     *   <li>Wypożyczenie nie może być już wcześniej zwrócone ({@code returnDate == null}).</li>
     * </ul>
     *
     * @param id        ID wypożyczenia do zwrotu
     * @param principal automatycznie wstrzyknięty — email z JWT
     * @return {@link BorrowResponse} z datą zwrotu
     */
    @PostMapping("/{id}/return")
    @Operation(summary = "Zwróć książkę", description = "Zwraca wypożyczoną książkę i zmienia jej status na AVAILABLE")
    @ApiResponse(responseCode = "200", description = "Książka zwrócona")
    @ApiResponse(responseCode = "409", description = "Książka nie była wypożyczona przez tego użytkownika lub już zwrócona")
    public BorrowResponse returnBook(@PathVariable Long id, Principal principal) {
        String userEmail = principal.getName();
        return borrowService.returnBook(id, userEmail);
    }
}