package com.library.library_system.scheduler;

import com.library.library_system.entity.Borrow;
import com.library.library_system.repository.BorrowRepository;
import com.library.library_system.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Automatyczne zadania cykliczne do wysyłania przypomnień mailowych.
 *
 * <p><b>Jak działa schedulowanie:</b>
 * <ul>
 *   <li>{@code @Component} — Spring tworzy instancję jako singleton.</li>
 *   <li>{@code @Scheduled(cron = "...")} — Spring uruchamia metodę zgodnie z wyrażeniem cron.
 *       Aby scheduling działał, klasa główna musi mieć {@code @EnableScheduling}
 *       (dodane w {@link com.library.library_system.LibrarySystemApplication}).</li>
 * </ul>
 *
 * <p><b>Wyrażenia cron (6 pól: sekunda minuta godzina dzień-miesiąca miesiąc dzień-tygodnia):</b>
 * <ul>
 *   <li>{@code 0 0 2 * * *} — codziennie o 2:00 w nocy (spóźnione).</li>
 *   <li>{@code 0 0 8 * * *} — codziennie o 8:00 rano (termin za ≤2 dni).</li>
 * </ul>
 *
 * <p><b>Dwa osobne zadania zamiast jednego:</b>
 * <ul>
 *   <li><b>Overdue</b> (2:00) — książki przeterminowane. Wiadomość z nagłówkiem "PILNE".
 *       Używa {@code findByReturnDateIsNullAndDueDateBefore(now)} — data zwrotu < teraz.</li>
 *   <li><b>Due soon</b> (8:00) — książki z terminem w ciągu najbliższych 2 dni.
 *       Używa {@code findByReturnDateIsNullAndDueDateBetween(now, now+2dni)}.
 *       NIE pokrywa się z overdue, bo overdue szuka {@code dueDate < now},
 *       a due soon szuka {@code dueDate >= now AND dueDate <= now+2dni}.</li>
 * </ul>
 * Rozdzielenie na dwa zadania daje różne godziny i różne treści maili —
 * przeterminowanie to pilna sprawa, a przypomnienie "za 2 dni" to uprzejme powiadomienie.
 *
 * <p><b>Logowanie:</b>
 * SLF4J zamiast {@code System.out.println} — logi trafiają do standardowego
 * loggera Spring Boota, więc są widoczne w konsoli i można je przekierować do pliku.
 * Każda wysyłka maila jest logowana z emailem odbiorcy.
 *
 * <p><b>Co się NIE wysyła:</b>
 * <ul>
 *   <li>Książki już zwrócone ({@code returnDate != null}) — pomijane przez zapytania.</li>
 *   <li>Książki nieaktywne (soft-deleted) — nie są wypożyczane, więc nie trafią do Borrow.</li>
 * </ul>
 *
 * @see BorrowRepository
 * @see EmailService
 * @see com.library.library_system.LibrarySystemApplication
 */
@Component
public class BorrowScheduler {

    // Logger SLF4J — standardowe logowanie w Spring Boot
    private static final Logger log = LoggerFactory.getLogger(BorrowScheduler.class);

    // Formatter daty używany w treści maili (np. "14.06.2026 o godzinie 14:30")
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy 'o godzinie' HH:mm");

    // Repozytorium do szukania wypożyczeń
    private final BorrowRepository borrowRepository;

    // Serwis do wysyłania maili
    private final EmailService emailService;

    public BorrowScheduler(BorrowRepository borrowRepository, EmailService emailService) {
        this.borrowRepository = borrowRepository;
        this.emailService = emailService;
    }

    /**
     * Codziennie o 2:00 — wysyła PONAGLENIA dla przeterminowanych wypożyczeń.
     *
     * <p>Wyszukuje wszystkie niezwrócone wypożyczenia, których {@code dueDate}
     * jest wcześniejszy niż aktualna data ({@code dueDate < now()}).
     *
     * <p>Mail zawiera:
     * <ul>
     *   <li>Nazwę książki.</li>
     *   <li>Datę, kiedy upłynął termin.</li>
     *   <li>Prośbę o jak najszybszy zwrot.</li>
     * </ul>
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void sendOverdueReminders() {
        log.info("Skaner spóźnionych wypożyczeń — start");

        // Szukamy wypożyczeń, gdzie termin zwrotu już minął
        List<Borrow> overdueBorrows = borrowRepository.findByReturnDateIsNullAndDueDateBefore(LocalDateTime.now());

        for (Borrow borrow : overdueBorrows) {
            String email = borrow.getUser().getEmail();
            String title = borrow.getBook().getTitle();
            String formattedDueDate = borrow.getDueDate().format(FORMATTER);

            emailService.sendSimpleEmail(
                    email,
                    "PILNE: Przypomnienie o zwrocie książki",
                    "Dzień dobry " + borrow.getUser().getName() + ",\n\n" +
                            "Przypominamy, że termin zwrotu książki '" + title + "' minął: " + formattedDueDate + ".\n" +
                            "Prosimy o jak najszybszy zwrot książki do biblioteki.\n\n" +
                            "Twoja Biblioteka"
            );
            log.info("Wysłano upomnienie (overdue) do: {}", email);
        }

        log.info("Skaner spóźnionych wypożyczeń — koniec ({} powiadomień)", overdueBorrows.size());
    }

    /**
     * Codziennie o 8:00 — wysyła PRZYPOMNIENIA o zbliżającym się terminie zwrotu.
     *
     * <p>Wyszukuje niezwrócone wypożyczenia z terminem między teraz a teraz+2 dni
     * ({@code dueDate >= now() AND dueDate <= now()+2dni}).
     *
     * <p>NIE pokrywa się z overdue, bo overdue szuka tylko {@code dueDate < now()}.
     * Dzięki temu użytkownik nie dostaje dwóch maili tego samego dnia —
     * najpierw przypomnienie (8:00), a jak nie zwróci, to ponaglenie (2:00 następnej nocy).
     *
     * <p>Mail zawiera:
     * <ul>
     *   <li>Nazwę książki.</li>
     *   <li>Datę planowanego zwrotu.</li>
     *   <li>Prośbę o zwrot w terminie (bez pośpiechu — to tylko przypomnienie).</li>
     * </ul>
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDueSoonReminders() {
        log.info("Skaner wypożyczeń z terminem za 2 dni — start");

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime twoDaysFromNow = now.plusDays(2);

        // Szukamy wypożyczeń z terminem między teraz a za 2 dni
        List<Borrow> dueSoonBorrows = borrowRepository.findByReturnDateIsNullAndDueDateBetween(now, twoDaysFromNow);

        for (Borrow borrow : dueSoonBorrows) {
            String email = borrow.getUser().getEmail();
            String title = borrow.getBook().getTitle();
            String formattedDueDate = borrow.getDueDate().format(FORMATTER);

            emailService.sendSimpleEmail(
                    email,
                    "Przypomnienie: zbliża się termin zwrotu książki",
                    "Dzień dobry " + borrow.getUser().getName() + ",\n\n" +
                            "Przypominamy, że termin zwrotu książki '" + title + "' upływa: " + formattedDueDate + ".\n" +
                            "Prosimy o zwrot książki w terminie.\n\n" +
                            "Twoja Biblioteka"
            );
            log.info("Wysłano przypomnienie (due soon) do: {}", email);
        }

        log.info("Skaner wypożyczeń z terminem za 2 dni — koniec ({} powiadomień)", dueSoonBorrows.size());
    }
}