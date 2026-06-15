package com.library.library_system.service;

import com.library.library_system.dto.BorrowRequest;
import com.library.library_system.dto.BorrowResponse;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Borrow;
import com.library.library_system.entity.User;
import com.library.library_system.enums.BookStatus;
import com.library.library_system.enums.Role;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.BorrowRepository;
import com.library.library_system.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
/** Unit tests for BorrowService using Mockito. Tests: borrowBook (success, throws when book inactive, throws when already borrowed, throws when days out of 3-30 range), returnBook (success, throws when not owner, throws when already returned), getMyActiveBorrows (returns only non-returned borrows), verifies confirmation email is sent on borrow. */
class BorrowServiceTest {

    @Mock
    private BorrowRepository borrowRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private BorrowService borrowService;

    private User user;
    private Book book;

    @BeforeEach
    void setUp() {
        user = new User(1L, "Jan Kowalski", "jan@example.com", "hashed", Role.USER);
        book = new Book(1L, "1984", null, null, "978-0-452-28423-4", BookStatus.AVAILABLE, "desc", true);
    }

    @Test
    void borrowBook_shouldCreateBorrowAndChangeStatus() {
        BorrowRequest request = new BorrowRequest(1L, 7);

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(borrowRepository.save(any(Borrow.class))).thenAnswer(inv -> {
            Borrow b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });
        doNothing().when(emailService).sendSimpleEmail(any(), any(), any());

        BorrowResponse response = borrowService.borrowBook(request, "jan@example.com");

        assertNotNull(response);
        assertEquals("1984", response.bookTitle());
        assertEquals(BookStatus.BORROWED, book.getStatus());
        assertNotNull(response.dueDate());
        verify(borrowRepository).save(any(Borrow.class));
        verify(emailService).sendSimpleEmail(eq("jan@example.com"), any(), any());
    }

    @Test
    void borrowBook_shouldThrowWhenBookInactive() {
        book.setActive(false);
        BorrowRequest request = new BorrowRequest(1L, 7);

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> borrowService.borrowBook(request, "jan@example.com"));
        assertTrue(ex.getMessage().contains("wycofana"));
    }

    @Test
    void borrowBook_shouldThrowWhenAlreadyBorrowed() {
        book.setStatus(BookStatus.BORROWED);
        BorrowRequest request = new BorrowRequest(1L, 7);

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> borrowService.borrowBook(request, "jan@example.com"));
        assertTrue(ex.getMessage().contains("wypożyczona"));
    }

    @Test
    void borrowBook_shouldThrowWhenDaysOutOfRange() {
        BorrowRequest tooFew = new BorrowRequest(1L, 2);
        BorrowRequest tooMany = new BorrowRequest(1L, 31);

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(IllegalArgumentException.class,
                () -> borrowService.borrowBook(tooFew, "jan@example.com"));

        assertThrows(IllegalArgumentException.class,
                () -> borrowService.borrowBook(tooMany, "jan@example.com"));
    }

    @Test
    void returnBook_shouldSetReturnDateAndChangeBookStatus() {
        Borrow borrow = new Borrow(1L, book, user, LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(2), null);

        when(borrowRepository.findById(1L)).thenReturn(Optional.of(borrow));
        when(borrowRepository.save(any(Borrow.class))).thenReturn(borrow);

        BorrowResponse response = borrowService.returnBook(1L, "jan@example.com");

        assertNotNull(response.returnDate());
        assertEquals(BookStatus.AVAILABLE, book.getStatus());
    }

    @Test
    void returnBook_shouldThrowWhenNotOwner() {
        Borrow borrow = new Borrow(1L, book, user, LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(2), null);

        when(borrowRepository.findById(1L)).thenReturn(Optional.of(borrow));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> borrowService.returnBook(1L, "other@example.com"));
        assertTrue(ex.getMessage().contains("Nie możesz zwrócić"));
    }

    @Test
    void returnBook_shouldThrowWhenAlreadyReturned() {
        Borrow borrow = new Borrow(1L, book, user, LocalDateTime.now().minusDays(5),
                LocalDateTime.now().plusDays(2), LocalDateTime.now());

        when(borrowRepository.findById(1L)).thenReturn(Optional.of(borrow));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> borrowService.returnBook(1L, "jan@example.com"));
        assertTrue(ex.getMessage().contains("już zwrócona"));
    }

    @Test
    void getMyActiveBorrows_shouldReturnOnlyActive() {
        Borrow active = new Borrow(1L, book, user, LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(6), null);

        when(userRepository.findByEmail("jan@example.com")).thenReturn(Optional.of(user));
        when(borrowRepository.findByUserAndReturnDateIsNull(user)).thenReturn(List.of(active));

        List<BorrowResponse> result = borrowService.getMyActiveBorrows("jan@example.com");

        assertEquals(1, result.size());
        assertNull(result.get(0).returnDate());
    }
}