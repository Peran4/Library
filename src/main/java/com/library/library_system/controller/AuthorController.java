package com.library.library_system.controller;

import com.library.library_system.dto.AuthorRequest;
import com.library.library_system.dto.AuthorResponse;
import com.library.library_system.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller do zarządzania autorami — pełny CRUD.
 *
 * <p><b>Mapowanie dostępu:</b>
 * <ul>
 *   <li>GET /api/authors, GET /api/authors/{id} — publiczne.</li>
 *   <li>POST, PUT, DELETE — tylko ADMIN (SecurityConfig).</li>
 * </ul>
 *
 * <p><b>Usuwanie autora:</b>
 * Rekord jest usuwany z bazy przez {@code deleteById()}.
 * Dzięki {@code ON DELETE CASCADE} w migracji V1,
 * PostgreSQL automatycznie usuwa też wiersze z tabeli łączącej {@code book_authors}.
 * Książki pozostają w bazie — tracą tylko powiązanie z usuniętym autorem.
 *
 * @see AuthorService
 */
@RestController
@RequestMapping("/api/authors")
@Tag(name = "Authors", description = "Zarządzanie autorami")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    /**
     * Tworzy nowego autora z imieniem i nazwiskiem.
     *
     * @param request dane autora (firstName, lastName)
     * @return {@link AuthorResponse} z ID, imieniem i nazwiskiem
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodaj autora", description = "Tworzy nowego autora")
    @ApiResponse(responseCode = "201", description = "Autor utworzony")
    public AuthorResponse createAuthor(@Valid @RequestBody AuthorRequest request) {
        return authorService.createAuthor(request);
    }

    /**
     * Zwraca listę wszystkich autorów.
     *
     * @return lista {@link AuthorResponse}
     */
    @GetMapping
    @Operation(summary = "Lista autorów", description = "Zwraca wszystkich autorów")
    public List<AuthorResponse> getAllAuthors() {
        return authorService.getAllAuthors();
    }

    /**
     * Zwraca pojedynczego autora po ID.
     *
     * @param id ID autora
     * @return {@link AuthorResponse}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Szczegóły autora", description = "Zwraca pojedynczego autora po ID")
    @ApiResponse(responseCode = "404", description = "Autor nie znaleziony")
    public AuthorResponse getAuthorById(@PathVariable Long id) {
        return authorService.getAuthorById(id);
    }

    /**
     * Aktualizuje imię i nazwisko autora.
     *
     * @param id      ID autora do edycji
     * @param request nowe dane autora
     * @return {@link AuthorResponse}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Edytuj autora", description = "Aktualizuje dane autora")
    @ApiResponse(responseCode = "404", description = "Autor nie znaleziony")
    public AuthorResponse updateAuthor(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return authorService.updateAuthor(id, request);
    }

    /**
     * Usuwa autora.
     * <p>ON DELETE CASCADE na {@code book_authors} automatycznie usuwa powiązania
     * książka-autor. Same książki NIE są usuwane.
     *
     * @param id ID autora do usunięcia
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usuń autora", description = "Usuwa autora. Cascade usuwa powiązania z książkami.")
    @ApiResponse(responseCode = "204", description = "Autor usunięty")
    public void deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
    }
}