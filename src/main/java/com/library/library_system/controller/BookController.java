package com.library.library_system.controller;

import com.library.library_system.dto.BookRequest;
import com.library.library_system.dto.BookResponse;
import com.library.library_system.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller do zarządzania książkami — CRUD z filtrowaniem i soft-delete.
 *
 * <p><b>Mapowanie dostępu:</b>
 * <ul>
 *   <li>GET /api/books, GET /api/books/{id} — publiczne (gość może przeglądać katalog).</li>
 *   <li>POST, PUT, PATCH, DELETE — tylko ADMIN (zdefiniowane w SecurityConfig).</li>
 * </ul>
 *
 * <p><b>Filtrowanie książek</b> (GET /api/books):
 * Obsługuje opcjonalne parametry {@code title}, {@code author}, {@code tag}.
 * Puste stringi są normalizowane do null (w serwisie), żeby nie zakłócać zapytania SQL.
 * Paginacja: page od 0, size domyślnie 10, sortBy domyślnie "title" rosnąco.
 *
 * <p><b>Soft delete</b> (DELETE /api/books/{id}):
 * Nie usuwa rekordu z bazy — ustawia {@code active = false}.
 * Dzięki temu historia wypożyczeń (Borrow) pozostaje spójna.
 * Książki z {@code active = false} nie pojawiają się w wynikach GET.
 *
 * <p><b>PATCH</b>:
 * Przyjmuje {@code Map<String, Object>} — tylko pola obecne w mapie są aktualizowane.
 * Obsługiwane klucze: {@code "title"}, {@code "description"}, {@code "isbn"}.
 *
 * @see BookService
 * @see com.library.library_system.repository.BookRepository#findByFilters
 */
@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Zarządzanie książkami")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Tworzy nową książkę z podanymi autorami i tagami.
     * <p>Autorzy i tagi są pobierani z bazy po ID podanych w requeście.
     * Jeśli któryś ID nie istnieje — rzucany jest {@code IllegalArgumentException} (400).
     * Nowa książka domyślnie ma status {@code AVAILABLE} i {@code active = true}.
     *
     * @param request dane książki (tytuł, opis, ISBN, lista ID autorów, lista ID tagów)
     * @return {@link BookResponse} z danymi utworzonej książki
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodaj książkę", description = "Tworzy nową książkę z podanymi autorami i tagami")
    @ApiResponse(responseCode = "201", description = "Książka utworzona")
    @ApiResponse(responseCode = "400", description = "Nieprawidłowe dane wejściowe")
    public BookResponse createBook(@Valid @RequestBody BookRequest request) {
        return bookService.createBook(request);
    }

    /**
     * Zwraca stronicowaną listę książek z opcjonalnym filtrowaniem i sortowaniem.
     * <p>Pokazuje tylko książki aktywne ({@code active = true}).
     * Filtrowanie po autorze działa na nazwisko ORAZ imię (LIKE).
     * Filtrowanie po tagu działa na dokładną nazwę (LOWER).
     *
     * @param title  fragment tytułu do wyszukania (opcjonalnie)
     * @param author fragment imienia lub nazwiska autora (opcjonalnie)
     * @param tag    dokładna nazwa tagu (opcjonalnie)
     * @param page   numer strony (0-indexed)
     * @param size   liczba elementów na stronie
     * @param sortBy pole do sortowania (domyślnie "title")
     * @return {@link Page} z listą {@link BookResponse}
     */
    @GetMapping
    @Operation(summary = "Lista książek", description = "Zwraca książki z opcjonalnym filtrowaniem, paginacją i sortowaniem")
    public Page<BookResponse> getAllBooks(
            @Parameter(description = "Filtruj po tytule") @RequestParam(required = false) String title,
            @Parameter(description = "Filtruj po autorze") @RequestParam(required = false) String author,
            @Parameter(description = "Filtruj po tagu") @RequestParam(required = false) String tag,
            @Parameter(description = "Numer strony (od 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Rozmiar strony") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sortuj po polu") @RequestParam(defaultValue = "title") String sortBy
    ) {
        return bookService.getBooks(title, author, tag, page, size, sortBy);
    }

    /**
     * Zwraca szczegóły pojedynczej książki.
     * <p>Ładuje autorów i tagi (leniwie, dlatego metoda w serwisie ma @Transactional(readOnly=true)).
     *
     * @param id ID książki
     * @return {@link BookResponse} z pełnymi danymi
     */
    @GetMapping("/{id}")
    @Operation(summary = "Szczegóły książki", description = "Zwraca pojedynczą książkę po ID")
    @ApiResponse(responseCode = "404", description = "Książka nie znaleziona")
    public BookResponse getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    /**
     * Aktualizuje wszystkie pola książki (pełna edycja).
     * <p>Wymaga ponownego podania wszystkich pól — autorów, tagów, ISBN itd.
     * Jeśli ID autora lub tagu nie istnieje — 404.
     *
     * @param id      ID książki do edycji
     * @param request nowe dane książki
     * @return {@link BookResponse} zaktualizowanej książki
     */
    @PutMapping("/{id}")
    @Operation(summary = "Edytuj książkę", description = "Aktualizuje wszystkie pola książki")
    @ApiResponse(responseCode = "404", description = "Książka nie znaleziona")
    public BookResponse updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.updateBook(id, request);
    }

    /**
     * Częściowa edycja książki — aktualizuje tylko podane pola.
     * <p>Przyjmuje JSON jako {@code Map<String, Object>}.
     * Obsługiwane klucze: {@code title}, {@code description}, {@code isbn}.
     * Pola nieobecne w mapie pozostają bez zmian.
     *
     * <p>Przykład body:
     * <pre>{@code {"title": "Nowy tytuł"}}</pre>
     *
     * @param id      ID książki do edycji
     * @param updates mapa z polami do aktualizacji
     * @return {@link BookResponse} zaktualizowanej książki
     */
    @PatchMapping("/{id}")
    @Operation(summary = "Częściowa edycja książki", description = "Aktualizuje wybrane pola książki (title, description, isbn)")
    @ApiResponse(responseCode = "404", description = "Książka nie znaleziona")
    public BookResponse patchBook(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return bookService.patchBook(id, updates);
    }

    /**
     * Soft-delete książki — ustawia {@code active = false} zamiast usuwać rekord.
     * <p>Dzięki temu historia wypożyczeń (Borrow) zachowuje referencję do książki.
     * Książka znika z katalogu (GET już jej nie pokazuje), ale Borrow dalej ma book_id.
     *
     * @param id ID książki do ukrycia
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usuń książkę", description = "Soft-delete — ustawia flagę active na false")
    @ApiResponse(responseCode = "204", description = "Książka usunięta")
    @ApiResponse(responseCode = "404", description = "Książka nie znaleziona")
    public void deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
    }
}