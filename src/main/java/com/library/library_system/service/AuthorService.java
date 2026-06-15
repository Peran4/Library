package com.library.library_system.service;

import com.library.library_system.dto.AuthorRequest;
import com.library.library_system.dto.AuthorResponse;
import com.library.library_system.entity.Author;
import com.library.library_system.repository.AuthorRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Pełny CRUD dla encji {@link Author}.
 *
 * <p>Metody transakcyjne:
 * <ul>
 *   <li>{@link #createAuthor(AuthorRequest)} — tworzy nową encję autora,
 *       wstawia nowy wiersz</li>
 *   <li>{@link #updateAuthor(Long, AuthorRequest)} — aktualizuje istniejący wiersz autora</li>
 *   <li>{@link #deleteAuthor(Long)} — usuwa wiersz autora; wiersze w tabeli łączącej
 *       {@code book_authors} odwołujące się do tego autora są automatycznie usuwane
 *       przez bazę danych przez {@code ON DELETE CASCADE}, więc ręczne czyszczenie
 *       nie jest potrzebne</li>
 * </ul>
 *
 * <p>Metody odczytujące ({@link #getAllAuthors()}, {@link #getAuthorById(Long)}) celowo
 * nie mają {@code @Transactional}, ponieważ zwracają DTO {@link AuthorResponse}, które
 * zawierają tylko proste pola ({@code id}, {@code firstName}, {@code lastName}) — bez
 * leniwych kolekcji ani obiektów proxy, więc sesja bazy danych nie jest potrzebna po
 * wykonaniu zapytania.
 */
@Service
public class AuthorService {
    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    /**
     * Tworzy nową encję autora z podanego DTO.
     *
     * @param request DTO zawierające {@code firstName} i {@code lastName}
     * @return utworzony autor zmapowany na {@link AuthorResponse}
     */
    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = new Author();
        author.setFirstName(request.firstName());
        author.setLastName(request.lastName());

        Author savedAuthor = authorRepository.save(author);
        return new AuthorResponse(savedAuthor.getId(), savedAuthor.getFirstName(), savedAuthor.getLastName());
    }

    /**
     * Pobiera wszystkich autorów jako listę DTO {@link AuthorResponse}.
     *
     * @return lista wszystkich autorów lub pusta lista jeśli brak
     */
    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll().stream()
                .map(a -> new AuthorResponse(a.getId(), a.getFirstName(), a.getLastName()))
                .toList();
    }

    /**
     * Pobiera pojedynczego autora po ID.
     *
     * @param id ID autora
     * @return autor zmapowany na {@link AuthorResponse}
     * @throws IllegalArgumentException jeśli autor o podanym ID nie istnieje
     */
    public AuthorResponse getAuthorById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono autora o ID: " + id));
        return new AuthorResponse(author.getId(), author.getFirstName(), author.getLastName());
    }

    /**
     * Aktualizuje imię i nazwisko istniejącego autora.
     *
     * @param id      ID autora do aktualizacji
     * @param request DTO zawierające nowe {@code firstName} i {@code lastName}
     * @return zaktualizowany autor zmapowany na {@link AuthorResponse}
     * @throws IllegalArgumentException jeśli autor o podanym ID nie istnieje
     */
    @Transactional
    public AuthorResponse updateAuthor(Long id, AuthorRequest request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono autora o ID: " + id));

        author.setFirstName(request.firstName());
        author.setLastName(request.lastName());

        Author savedAuthor = authorRepository.save(author);
        return new AuthorResponse(savedAuthor.getId(), savedAuthor.getFirstName(), savedAuthor.getLastName());
    }

    /**
     * Usuwa autora po ID. Ograniczenie {@code ON DELETE CASCADE} PostgreSQL na
     * tabeli łączącej {@code book_authors} automatycznie usuwa powiązania z książkami —
     * wszystkie wiersze łączące tego autora z książkami są automatycznie usuwane
     * przez bazę danych, ręczne czyszczenie tabeli łączącej nie jest wymagane.
     *
     * @param id ID autora do usunięcia
     * @throws IllegalArgumentException jeśli autor o podanym ID nie istnieje
     */
    @Transactional
    public void deleteAuthor(Long id) {
        if (!authorRepository.existsById(id)) {
            throw new IllegalArgumentException("Nie znaleziono autora o ID: " + id);
        }
        authorRepository.deleteById(id);
    }
}
