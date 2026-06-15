package com.library.library_system.service;


import com.library.library_system.dto.BorrowRequest;
import com.library.library_system.dto.BorrowResponse;
import com.library.library_system.entity.Book;
import com.library.library_system.entity.Borrow;
import com.library.library_system.entity.User;
import com.library.library_system.enums.BookStatus;
import com.library.library_system.repository.BookRepository;
import com.library.library_system.repository.BorrowRepository;
import com.library.library_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Silnik wypożyczeń — orkiestruje wypożyczenia i zwroty książek.
 *
 * <h3>Flow wypożyczenia ({@link #borrowBook(BorrowRequest, String)})</h3>
 * <ol>
 *     <li>Pobieramy zalogowanego {@link User} po emailu.</li>
 *     <li>Pobieramy {@link Book} po ID z requestu.</li>
 *     <li><strong>Walidacja 1 — dostępność:</strong> książka musi być
 *         {@code active} (niewycofana z biblioteki) i jej status musi być
 *         {@link BookStatus#AVAILABLE}. Naruszenia rzucają
 *         {@link IllegalStateException}.</li>
 *     <li><strong>Walidacja 2 — okno wypożyczenia:</strong> żądana liczba
 *         dni musi być między 3 a 30 włącznie. Naruszenia rzucają
 *         {@link IllegalArgumentException}.</li>
 *     <li>Ustawiamy status książki na {@link BookStatus#BORROWED} i zapisujemy.</li>
 *     <li>Tworzymy nowy rekord {@link Borrow} z bieżącym timestampem jako
 *         {@code borrowDate} i obliczonym {@code dueDate} (teraz + borrowDays).</li>
 *     <li>Wysyłamy <strong>e-mail z potwierdzeniem</strong> przez
 *         {@link EmailService#sendSimpleEmail} zawierający tytuł książki,
 *         imię wypożyczającego i sformatowaną datę zwrotu.</li>
 *     <li>Zwracamy DTO {@link BorrowResponse}.</li>
 * </ol>
 *
 * <h3>Flow zwrotu ({@link #returnBook(Long, String)})</h3>
 * <ol>
 *     <li>Pobieramy rekord {@link Borrow} po ID.</li>
 *     <li><strong>Walidacja 1 — własność:</strong> email zalogowanego
 *         użytkownika musi pasować do emaila na rekordzie wypożyczenia
 *         ({@link IllegalStateException} w przeciwnym razie).</li>
 *     <li><strong>Walidacja 2 — jeszcze niezwrócone:</strong>
 *         {@code returnDate} musi być {@code null}
 *         ({@link IllegalStateException} w przeciwnym razie).</li>
 *     <li>Ustawiamy {@code returnDate} na teraz na rekordzie wypożyczenia.</li>
 *     <li>Przywracamy status książki na {@link BookStatus#AVAILABLE} i
 *         zapisujemy obie encje. <strong>Nie wysyłamy e-maila</strong> przy zwrocie;
 *         tylko wypożyczenie generuje potwierdzenie.</li>
 *     <li>Zwracamy DTO {@link BorrowResponse}.</li>
 * </ol>
 *
 * <h3>Granice transakcji</h3>
 * {@link #borrowBook} i {@link #returnBook} mają adnotację
 * {@link Transactional @Transactional}, ponieważ wykonują zapisy do
 * obu tabel {@code borrow} i {@code book}. Opakowanie ich w jedną
 * transakcję zapewnia atomowość — jeśli zapis statusu książki się powiedzie,
 * ale zapis rekordu wypożyczenia nie, obie zmiany są cofane.
 * <p>
 * {@link #getMyActiveBorrows} <strong>nie</strong> jest transakcyjna, ponieważ
 * tylko odczytuje. Helper {@code convertToResponse} odwołuje się do
 * {@code borrow.getBook().getTitle()}, co działa poprawnie dzięki domyślnemu
 * eager fetch Hibernate na relacjach {@code @ManyToOne} (encja {@code Book}
 * jest ładowana razem z {@code Borrow} w jednym zapytaniu).
 */
@Service
public class BorrowService {
    private final BorrowRepository borrowRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public BorrowService(BorrowRepository borrowRepository, BookRepository bookRepository, UserRepository userRepository, EmailService emailService) {
        this.borrowRepository = borrowRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * Wypożycza książkę dla zalogowanego użytkownika.
     *
     * <h4>Kroki</h4>
     * <ol>
     *     <li>Pobieramy {@link User} po emailu — rzuca
     *         {@link IllegalArgumentException} jeśli nie znaleziono.</li>
     *     <li>Pobieramy {@link Book} po ID — rzuca
     *         {@link IllegalArgumentException} jeśli nie znaleziono.</li>
     *     <li>Walidujemy czy książka jest {@code active} (niewycofana);
     *         w przeciwnym razie rzucamy {@link IllegalStateException}.</li>
     *     <li>Walidujemy czy status książki to {@link BookStatus#AVAILABLE};
     *         w przeciwnym razie rzucamy {@link IllegalStateException}.</li>
     *     <li>Walidujemy czy {@code borrowDays} jest w [3, 30];
     *         w przeciwnym razie rzucamy {@link IllegalArgumentException}.</li>
     *     <li>Ustawiamy status książki na {@link BookStatus#BORROWED} i zapisujemy.</li>
     *     <li>Tworzymy encję {@link Borrow} z {@code borrowDate = now},
     *         {@code dueDate = now + borrowDays} i zapisujemy.</li>
     *     <li>Wysyłamy e-mail z potwierdzeniem do użytkownika przez
     *         {@link EmailService}.</li>
     *     <li>Zwracamy DTO {@link BorrowResponse} ze szczegółami wypożyczenia.</li>
     * </ol>
     *
     * @param request   dane wypożyczenia (ID książki, liczba dni)
     * @param userEmail email zalogowanego użytkownika (z JWT)
     * @return {@link BorrowResponse} zawierający id wypożyczenia, tytuł książki,
     *         imię użytkownika, daty wypożyczenia/zwrotu/oddania
     * @throws IllegalArgumentException jeśli użytkownik nie znaleziony, książka
     *         nie znaleziona lub {@code borrowDays} poza zakresem
     * @throws IllegalStateException    jeśli książka jest nieaktywna lub już wypożyczona
     */
    @Transactional
    public BorrowResponse borrowBook(BorrowRequest request, String userEmail) {
        // Krok 1: Pobieramy zalogowanego użytkownika
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika o e-mailu: " + userEmail));

        // Krok 2: Pobieramy książkę
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono książki o ID: " + request.bookId()));

        // WALIDACJA 1: Czy książka jest aktywna i dostępna do wypożyczenia?
        if (!book.isActive()) {
            throw new IllegalStateException("Ta książka została wycofana z biblioteki.");
        }
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalStateException("Ta książka jest obecnie wypożyczona przez kogoś innego.");
        }

        // WALIDACJA 2: Czy czas wypożyczenia mieści się w zakresie 3–30 dni?
        if (request.borrowDays() < 3 || request.borrowDays() > 30) {
            throw new IllegalArgumentException("Czas wypożyczenia musi wynosić od 3 do 30 dni.");
        }

        // Zmieniamy status książki na BORROWED
        book.setStatus(BookStatus.BORROWED);
        bookRepository.save(book);

        // Tworzymy rekord wypożyczenia i zapisujemy
        Borrow borrow = new Borrow();
        borrow.setBook(book);
        borrow.setUser(user);
        borrow.setBorrowDate(LocalDateTime.now());
        borrow.setDueDate(LocalDateTime.now().plusDays(request.borrowDays()));

        Borrow savedBorrow = borrowRepository.save(borrow);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy 'o godzinie' HH:mm");
        String formattedDueDate = borrow.getDueDate().format(formatter);

        // Wysyłamy e-mail z potwierdzeniem
        emailService.sendSimpleEmail(
                user.getEmail(),
                "Potwierdzenie wypożyczenia książki",
                   "Dzień dobry " + user.getName() + ",\n\n" +
                        "Pomyślnie wypożyczyłeś książkę '" + book.getTitle() + "'.\n" +
                        "Termin zwrotu mija: " + formattedDueDate + ".\n\n" +
                        "Dziękujemy, Twoja Biblioteka!"
        );

        // Zwracamy odpowiedź DTO
        return new BorrowResponse(
                savedBorrow.getId(),
                savedBorrow.getBook().getTitle(),
                savedBorrow.getUser().getName(),
                savedBorrow.getBorrowDate(),
                savedBorrow.getDueDate(),
                savedBorrow.getReturnDate()
        );
    }

    /**
     * Zwraca wszystkie aktywne (jeszcze niezwrócone) wypożyczenia dla zalogowanego użytkownika.
     *
     * <p>Ta metoda <strong>nie</strong> ma adnotacji
     * {@link Transactional @Transactional}, ponieważ tylko odczytuje.
     * Relacja {@code Borrow → Book} to {@code @ManyToOne}
     * (domyślny fetch = eager), więc {@code borrow.getBook().getTitle()} wewnątrz
     * {@link #convertToResponse(Borrow)} działa bez konieczności aktywnego
     * kontekstu persystencji.</p>
     *
     * @param userEmail email zalogowanego użytkownika
     * @return lista DTO {@link BorrowResponse} dla wszystkich wypożyczeń gdzie
     *         {@code returnDate} jest {@code null}; pusta lista jeśli brak
     * @throws IllegalArgumentException jeśli użytkownik nie znaleziony
     */
    public List<BorrowResponse> getMyActiveBorrows(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono użytkownika."));

        return borrowRepository.findByUserAndReturnDateIsNull(user).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Zwraca wypożyczoną książkę — oznacza wypożyczenie jako zakończone i przywraca
     * dostępność książki.
     *
     * <h4>Kroki</h4>
     * <ol>
     *     <li>Pobieramy rekord {@link Borrow} po ID — rzuca
     *         {@link IllegalArgumentException} jeśli nie znaleziono.</li>
     *     <li>Walidujemy czy email zalogowanego użytkownika pasuje do emaila
     *         zapisanego na rekordzie wypożyczenia. Zapobiega to zwracaniu
     *         cudzych książek. Rzuca {@link IllegalStateException} przy niezgodności.</li>
     *     <li>Walidujemy czy wypożyczenie nie zostało już wcześniej zwrócone
     *         ({@code returnDate == null}). Rzuca {@link IllegalStateException}
     *         jeśli już zwrócone.</li>
     *     <li>Ustawiamy {@code returnDate} wypożyczenia na bieżący timestamp.</li>
     *     <li>Przywracamy status powiązanej książki na
     *         {@link BookStatus#AVAILABLE} i zapisujemy książkę.</li>
     *     <li>Zapisujemy zaktualizowany rekord wypożyczenia.</li>
     *     <li>Zwracamy DTO {@link BorrowResponse}. Nie wysyłamy e-maila przy
     *         zwrocie — tylko początkowe wypożyczenie generuje e-mail
     *         z potwierdzeniem.</li>
     * </ol>
     *
     * @param borrowId  ID rekordu wypożyczenia do zakończenia
     * @param userEmail email zalogowanego użytkownika do walidacji własności
     * @return DTO {@link BorrowResponse} ze zaktualizowanym wypożyczeniem (teraz zawiera
     *         niepusty {@code returnDate})
     * @throws IllegalArgumentException jeśli nie znaleziono wypożyczenia o podanym ID
     * @throws IllegalStateException    jeśli wypożyczenie nie należy do
     *         zalogowanego użytkownika lub zostało już zwrócone
     */
    @Transactional
    public BorrowResponse returnBook(Long borrowId, String userEmail) {
        // Pobieramy rekord wypożyczenia
        Borrow borrow = borrowRepository.findById(borrowId)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono wypożyczenia o ID: " + borrowId));

        // Walidacja: Czy to na pewno ten użytkownik zwraca książkę?
        if (!borrow.getUser().getEmail().equals(userEmail)) {
            throw new IllegalStateException("Nie możesz zwrócić książki, która nie została wypożyczona przez Ciebie.");
        }

        // Walidacja: Czy książka nie została już zwrócona wcześniej?
        if (borrow.getReturnDate() != null) {
            throw new IllegalStateException("Ta książka została już zwrócona.");
        }

        // Zmiana statusu wypożyczenia – ustawiamy datę zwrotu na teraz
        borrow.setReturnDate(LocalDateTime.now());

        // Zmiana statusu książki z powrotem na AVAILABLE
        Book book = borrow.getBook();
        book.setStatus(BookStatus.AVAILABLE);
        bookRepository.save(book);

        Borrow savedBorrow = borrowRepository.save(borrow);

        return convertToResponse(savedBorrow);
    }

    /**
     * Mapowanie encji {@link Borrow} na DTO {@link BorrowResponse}.
     *
     * <p>Wydzielone aby uniknąć duplikacji kodu między
     * {@link #borrowBook}, {@link #getMyActiveBorrows} i
     * {@link #returnBook}.</p>
     *
     * @param borrow encja do zmapowania
     * @return w pełni wypełnione DTO odpowiedzi
     */
    private BorrowResponse convertToResponse(Borrow borrow) {
        return new BorrowResponse(
                borrow.getId(),
                borrow.getBook().getTitle(),
                borrow.getUser().getName(),
                borrow.getBorrowDate(),
                borrow.getDueDate(),
                borrow.getReturnDate()
        );
    }
}
