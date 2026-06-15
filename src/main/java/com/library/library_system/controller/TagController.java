package com.library.library_system.controller;

import com.library.library_system.dto.TagRequest;
import com.library.library_system.dto.TagResponse;
import com.library.library_system.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller do zarządzania tagami — pełny CRUD.
 *
 * <p><b>Mapowanie dostępu:</b>
 * <ul>
 *   <li>GET /api/tags, GET /api/tags/{id} — publiczne.</li>
 *   <li>POST, PUT, DELETE — tylko ADMIN (SecurityConfig).</li>
 * </ul>
 *
 * <p><b>Usuwanie tagu:</b>
 * Rekord jest usuwany z bazy przez {@code deleteById()}.
 * Dzięki {@code ON DELETE CASCADE} w migracji V1,
 * PostgreSQL automatycznie usuwa też wiersze z tabeli łączącej {@code book_tags}.
 * Książki pozostają w bazie — tracą tylko ten tag.
 *
 * @see TagService
 */
@RestController
@RequestMapping("/api/tags")
@Tag(name = "Tags", description = "Zarządzanie tagami")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * Tworzy nowy tag o podanej nazwie.
     * <p>Nazwa tagu jest unikalna w bazie — próba utworzenia duplikatu
     * zakończy się błędem bazy danych (constraint violation).
     *
     * @param request dane tagu (name — pole wymagane, @NotBlank)
     * @return {@link TagResponse} z ID i nazwą
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Dodaj tag", description = "Tworzy nowy tag")
    @ApiResponse(responseCode = "201", description = "Tag utworzony")
    @ApiResponse(responseCode = "400", description = "Nieprawidłowe dane")
    public TagResponse createTag(@Valid @RequestBody TagRequest request) {
        return tagService.createTag(request);
    }

    /**
     * Zwraca listę wszystkich tagów w systemie.
     *
     * @return lista {@link TagResponse}
     */
    @GetMapping
    @Operation(summary = "Lista tagów", description = "Zwraca wszystkie tagi")
    public List<TagResponse> getAllTags() {
        return tagService.getAllTags();
    }

    /**
     * Zwraca pojedynczy tag po ID.
     *
     * @param id ID tagu
     * @return {@link TagResponse}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Szczegóły tagu", description = "Zwraca pojedynczy tag po ID")
    @ApiResponse(responseCode = "404", description = "Tag nie znaleziony")
    public TagResponse getTagById(@PathVariable Long id) {
        return tagService.getTagById(id);
    }

    /**
     * Aktualizuje nazwę tagu.
     *
     * @param id      ID tagu do edycji
     * @param request nowa nazwa tagu
     * @return {@link TagResponse}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Edytuj tag", description = "Aktualizuje nazwę tagu")
    @ApiResponse(responseCode = "404", description = "Tag nie znaleziony")
    public TagResponse updateTag(@PathVariable Long id, @Valid @RequestBody TagRequest request) {
        return tagService.updateTag(id, request);
    }

    /**
     * Usuwa tag.
     * <p>ON DELETE CASCADE na {@code book_tags} automatycznie usuwa powiązania
     * książka-tag. Same książki NIE są usuwane.
     *
     * @param id ID tagu do usunięcia
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Usuń tag", description = "Usuwa tag. Cascade usuwa powiązania z książkami.")
    @ApiResponse(responseCode = "204", description = "Tag usunięty")
    public void deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
    }
}