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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
/** Unit tests for BookService using Mockito. Tests: createBook (success, authorNotFound), getBookById (found, notFound), deleteBook (soft delete sets active=false, throws when not found), updateBook (full update), patchBook (partial update of title only). */
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private TagRepository tagRepository;
    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookService bookService;

    private Author author;
    private Tag tag;
    private Book book;

    @BeforeEach
    void setUp() {
        author = new Author(1L, "George", "Orwell", null);
        tag = new Tag(1L, "Dystopian", null);
        book = new Book(1L, "1984", Set.of(author), Set.of(tag), "978-0-452-28423-4", BookStatus.AVAILABLE, "A dystopian novel.", true);
    }

    @Test
    void createBook_shouldReturnBookResponse() {
        BookRequest request = new BookRequest("1984", "A dystopian novel.", "978-0-452-28423-4", Set.of(1L), Set.of(1L));

        when(authorRepository.findAllById(request.authorIds())).thenReturn(List.of(author));
        when(tagRepository.findAllById(request.tagIds())).thenReturn(List.of(tag));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookResponse response = bookService.createBook(request);

        assertNotNull(response);
        assertEquals("1984", response.title());
        assertEquals("AVAILABLE", response.status());
        assertEquals(1, response.authors().size());
        assertEquals(1, response.tags().size());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_shouldThrowWhenAuthorNotFound() {
        BookRequest request = new BookRequest("1984", "Desc", "978-0-452-28423-4", Set.of(99L), null);

        when(authorRepository.findAllById(request.authorIds())).thenReturn(List.of());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookService.createBook(request));
        assertTrue(ex.getMessage().contains("Nie znaleziono podanych autorów"));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void getBookById_shouldReturnBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookResponse response = bookService.getBookById(1L);

        assertEquals("1984", response.title());
        assertEquals(1L, response.id());
    }

    @Test
    void getBookById_shouldThrowWhenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookService.getBookById(99L));
        assertTrue(ex.getMessage().contains("Nie znaleziono książki"));
    }

    @Test
    void deleteBook_shouldSetActiveToFalse() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        bookService.deleteBook(1L);

        assertFalse(book.isActive());
        verify(bookRepository).save(book);
    }

    @Test
    void deleteBook_shouldThrowWhenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> bookService.deleteBook(99L));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_shouldUpdateAllFields() {
        BookRequest request = new BookRequest("New Title", "New Desc", "978-0-000-00000-0", Set.of(1L), Set.of(1L));

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(authorRepository.findAllById(request.authorIds())).thenReturn(List.of(author));
        when(tagRepository.findAllById(request.tagIds())).thenReturn(List.of(tag));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookResponse response = bookService.updateBook(1L, request);

        assertEquals("New Title", response.title());
        assertEquals("New Desc", response.description());
        assertEquals("978-0-000-00000-0", response.isbn());
    }

    @Test
    void patchBook_shouldUpdateOnlyProvidedFields() {
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("title", "Patched Title");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookResponse response = bookService.patchBook(1L, updates);

        assertEquals("Patched Title", response.title());
        assertEquals("A dystopian novel.", response.description());
    }
}