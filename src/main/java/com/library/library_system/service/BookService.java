package com.library.library_system.service;

import com.library.library_system.dto.AuthorResponse;
import com.library.library_system.dto.BookRequest;
import com.library.library_system.dto.BookResponse;
import com.library.library_system.dto.TagResponse;
import com.library.library_system.entity.Author;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Tag;
import com.library.library_system.enums.BookStatus;
import com.library.library_system.repository.AuthorRepository;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.TagRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serwis zarządzania książkami — pełny CRUD z filtrowaniem, paginacją i soft-delete.
 *
 * <p><b>Dlaczego {@code @Transactional}:</b>
 * <ul>
 *   <li>Metody zapisujące (create, update, patch, delete) — {@code @Transactional} bez parametrów.
 *       Wszystkie operacje na bazie w ramach jednej transakcji: jeśli coś pójdzie nie tak,
 *       całość jest cofana (rollback), baza zostaje w spójnym stanie.</li>
 *   <li>Metody odczytujące (getBooks, getBookById) — {@code @Transactional(readOnly = true)}.
 *       Optymalizacja Hibernate: pomija dirty checking, nie blokuje wierszy.
 *       KONIECZNE — autorzy i tagi w Book są {@code FetchType.LAZY},
 *       więc bez otwartej sesji Hibernate rzuci {@code LazyInitializationException}.</li>
 * </ul>
 *
 * <p><b>Soft delete</b> (deleteBook):
 * <ul>
 *   <li>Nie usuwa rekordu z bazy — ustawia {@code active = false}.</li>
 *   <li>Dzięki temu historia wypożyczeń (Borrow) ma ważną referencję {@code book_id}.</li>
 *   <li>Zapytanie {@code findByFilters} w repozytorium filtruje {@code WHERE b.active = true},
 *       więc "usunięte" książki znikają z katalogu, ale Borrow dalej działa.</li>
 * </ul>
 *
 * <p><b>Filtrowanie</b> (getBooks):
 * Puste stringi ze Swaggera/Postmana są normalizowane do null —
 * {@code :title IS NULL} w JPQL jest wtedy TRUE i warunek jest pomijany.
 *
 * <p><b>PATCH</b> (częściowa edycja):
 * Przyjmuje {@code Map<String, Object>} — tylko klucze obecne w mapie są aktualizowane.
 * Obsługiwane: {@code "title"}, {@code "description"}, {@code "isbn"}.
 * Autorzy i tagi NIE są obsługiwani przez PATCH (użyj PUT do pełnej edycji).
 *
 * @see BookRepository
 * @see com.library.library_system.controller.BookController
 */
@Service
public class BookService {

    private final BookRepository bookRepository;
    private final TagRepository tagRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, TagRepository tagRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.tagRepository = tagRepository;
        this.authorRepository = authorRepository;
    }

    /**
     * Tworzy nową książkę — waliduje istnienie autorów i tagów po ID,
     * ustawia status AVAILABLE, zapisuje do bazy.
     *
     * @param request dane książki (tytuł, opis, ISBN, lista ID autorów, lista ID tagów)
     * @return {@link BookResponse} z danymi utworzonej książki
     * @throws IllegalArgumentException jeśli któryś z podanych authorIds nie istnieje
     */
    @Transactional
    public BookResponse createBook(BookRequest request) {
        // Krok 1: Pobieramy autorów po ID — jeśli liczba się nie zgadza, ktoś podał nieistniejące ID
        List<Author> authors = authorRepository.findAllById(request.authorIds());
        if (authors.size() != request.authorIds().size()) {
            throw new IllegalArgumentException("Nie znaleziono podanych autorów");
        }

        // Tagi są opcjonalne — jeśli null, pusta lista
        Set<Long> tagIds = request.tagIds();
        List<Tag> tags = tagIds != null ? tagRepository.findAllById(tagIds) : List.of();

        Book book = new Book();
        book.setTitle(request.title());
        book.setDescription(request.description());
        book.setIsbn(request.isbn());
        book.setStatus(BookStatus.AVAILABLE);  // Nowa książka zawsze dostępna
        book.setAuthors(new HashSet<>(authors));
        book.setTags(new HashSet<>(tags));

        Book savedBook = bookRepository.save(book);
        return convertToResponse(savedBook);
    }

    /**
     * Zwraca stronicowaną listę książek z opcjonalnym filtrowaniem i sortowaniem.
     * <p>Pokazuje tylko książki z {@code active = true}.
     * Puste stringi z requestu są normalizowane do null (puste stringi dają błędne wyniki w SQL).
     *
     * @param title  fragment tytułu (LIKE, opcjonalnie)
     * @param author fragment imienia lub nazwiska (LIKE, opcjonalnie)
     * @param tag    dokładna nazwa tagu (opcjonalnie)
     * @param page   numer strony (0-indexed)
     * @param size   rozmiar strony
     * @param sortBy pole do sortowania
     * @return strona z listą {@link BookResponse}
     */
    @Transactional(readOnly = true)
    public Page<BookResponse> getBooks(String title, String author, String tag, int page,
                                       int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());

        // Normalizacja pustych stringów do null — inaczej SQL szukałby LIKE '%%' zamiast pominąć warunek
        String titleParam = (title != null && !title.trim().isEmpty()) ? title : null;
        String authorParam = (author != null && !author.trim().isEmpty()) ? author : null;
        String tagParam = (tag != null && !tag.trim().isEmpty()) ? tag : null;

        return bookRepository.findByFilters(titleParam, authorParam, tagParam, pageable)
                .map(this::convertToResponse);
    }

    /**
     * Mapowanie encji Book na DTO BookResponse.
     * <p>Wyciąga autorów i tagi z leniwych kolekcji (wymaga aktywnej sesji Hibernate).
     */
    private BookResponse convertToResponse(Book book) {
        Set<AuthorResponse> authorResponses = book.getAuthors().stream()
                .map(a -> new AuthorResponse(a.getId(), a.getFirstName(), a.getLastName()))
                .collect(Collectors.toSet());

        Set<TagResponse> tagResponses = book.getTags().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .collect(Collectors.toSet());

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getDescription(),
                book.getIsbn(),
                book.getStatus().name(),
                authorResponses,
                tagResponses
        );
    }

    /**
     * Soft-delete — ustawia {@code active = false}.
     * <p>Książka znika z katalogu (GET już jej nie pokazuje),
     * ale historia wypożyczeń pozostaje spójna.
     *
     * @param id ID książki do ukrycia
     * @throws IllegalArgumentException jeśli książka nie istnieje
     */
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("There is no book with " + id + " id"));

        book.setActive(false);
        bookRepository.save(book);
    }

    /**
     * Pojedyncza książka po ID — ładuje autorów i tagi (leniwe kolekcje).
     *
     * @param id ID książki
     * @return {@link BookResponse}
     * @throws IllegalArgumentException jeśli książka nie istnieje
     */
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono książki o ID: " + id));
        return convertToResponse(book);
    }

    /**
     * Pełna edycja książki — nadpisuje wszystkie pola, autorów i tagi.
     * <p>Wymaga ponownego podania WSZYSTKICH pól — to nie jest PATCH.
     *
     * @param id      ID książki
     * @param request nowe dane
     * @return {@link BookResponse}
     * @throws IllegalArgumentException jeśli książka lub autorzy nie istnieją
     */
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono książki o ID: " + id));

        List<Author> authors = authorRepository.findAllById(request.authorIds());
        if (authors.size() != request.authorIds().size()) {
            throw new IllegalArgumentException("Nie znaleziono podanych autorów");
        }
        Set<Long> tagIds = request.tagIds();
        List<Tag> tags = tagIds != null ? tagRepository.findAllById(tagIds) : List.of();

        book.setTitle(request.title());
        book.setDescription(request.description());
        book.setIsbn(request.isbn());
        book.setAuthors(new HashSet<>(authors));
        book.setTags(new HashSet<>(tags));

        Book savedBook = bookRepository.save(book);
        return convertToResponse(savedBook);
    }

    /**
     * Częściowa edycja książki — aktualizuje tylko pola obecne w mapie.
     * <p>Obsługiwane klucze: {@code "title"}, {@code "description"}, {@code "isbn"}.
     * Autorzy i tagi NIE są tu obsługiwani — użyj PUT.
     *
     * @param id      ID książki
     * @param updates mapa z polami do aktualizacji (tylko podane klucze są zmieniane)
     * @return {@link BookResponse}
     */
    @Transactional
    public BookResponse patchBook(Long id, java.util.Map<String, Object> updates) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono książki o ID: " + id));

        if (updates.containsKey("title")) {
            book.setTitle((String) updates.get("title"));
        }
        if (updates.containsKey("description")) {
            book.setDescription((String) updates.get("description"));
        }
        if (updates.containsKey("isbn")) {
            book.setIsbn((String) updates.get("isbn"));
        }

        Book savedBook = bookRepository.save(book);
        return convertToResponse(savedBook);
    }
}
