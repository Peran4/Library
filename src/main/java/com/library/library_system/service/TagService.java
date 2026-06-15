package com.library.library_system.service;

import com.library.library_system.dto.TagRequest;
import com.library.library_system.dto.TagResponse;
import com.library.library_system.entity.Tag;
import com.library.library_system.repository.TagRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Pełny CRUD dla encji {@link Tag}.
 *
 * <p>Ten sam wzorzec transakcyjny co {@link AuthorService}:
 * create, update i delete mają {@code @Transactional}, natomiast odczyty
 * nie (zwracane DTO {@link TagResponse} zawierają tylko proste pola —
 * {@code id} i {@code name} — bez leniwych kolekcji ani proxy).
 *
 * <p><b>Obsługa duplikatów nazw:</b> Baza danych ma unikalne ograniczenie
 * na {@code tag.name}. Próba utworzenia lub aktualizacji tagu z nazwą,
 * która już istnieje, kończy się wyjątkiem {@code DataIntegrityViolationException}
 * (HTTP 500). Ta metoda nie przechwytuje wyjątku. Aby zwrócić czystszą
 * odpowiedź klientowi (np. 409 Conflict), można dodać sprawdzenie
 * {@code existsByName(String)} w repozytorium lub opakować save w blok
 * {@code try-catch}.
 *
 * <p>Delete kaskaduje do tabeli łączącej {@code book_tags} przez ograniczenie
 * {@code ON DELETE CASCADE} w bazie danych.
 */
@Service
public class TagService {
    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    /**
     * Tworzy nowy tag z podaną nazwą.
     *
     * @param request DTO zawierające {@code name}
     * @return utworzony tag zmapowany na {@link TagResponse}
     * @throws org.springframework.dao.DataIntegrityViolationException
     *         jeśli tag o tej nazwie już istnieje (naruszenie unikalnego ograniczenia)
     */
    @Transactional
    public TagResponse createTag(TagRequest request) {
        Tag tag = new Tag();
        tag.setName(request.name());

        Tag savedTag = tagRepository.save(tag);
        return new TagResponse(savedTag.getId(), savedTag.getName());
    }

    /**
     * Pobiera wszystkie tagi jako listę DTO {@link TagResponse}.
     *
     * @return lista wszystkich tagów lub pusta lista jeśli brak
     */
    public List<TagResponse> getAllTags() {
        return tagRepository.findAll().stream()
                .map(t -> new TagResponse(t.getId(), t.getName()))
                .toList();
    }

    /**
     * Pobiera pojedynczy tag po ID.
     *
     * @param id ID tagu
     * @return tag zmapowany na {@link TagResponse}
     * @throws IllegalArgumentException jeśli tag o podanym ID nie istnieje
     */
    public TagResponse getTagById(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono tagu o ID: " + id));
        return new TagResponse(tag.getId(), tag.getName());
    }

    /**
     * Aktualizuje nazwę istniejącego tagu.
     *
     * @param id      ID tagu do aktualizacji
     * @param request DTO zawierające nową {@code name}
     * @return zaktualizowany tag zmapowany na {@link TagResponse}
     * @throws IllegalArgumentException jeśli tag o podanym ID nie istnieje
     * @throws org.springframework.dao.DataIntegrityViolationException
     *         jeśli nowa nazwa należy już do innego tagu (naruszenie unikalnego ograniczenia)
     */
    @Transactional
    public TagResponse updateTag(Long id, TagRequest request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono tagu o ID: " + id));

        tag.setName(request.name());

        Tag savedTag = tagRepository.save(tag);
        return new TagResponse(savedTag.getId(), savedTag.getName());
    }

    /**
     * Usuwa tag po ID. Ograniczenie {@code ON DELETE CASCADE} na poziomie bazy danych
     * na tabeli {@code book_tags} automatycznie usuwa wszystkie wiersze tabeli łączącej
     * odwołujące się do tego tagu.
     *
     * @param id ID tagu do usunięcia
     * @throws IllegalArgumentException jeśli tag o podanym ID nie istnieje
     */
    @Transactional
    public void deleteTag(Long id) {
        if (!tagRepository.existsById(id)) {
            throw new IllegalArgumentException("Nie znaleziono tagu o ID: " + id);
        }
        tagRepository.deleteById(id);
    }
}
