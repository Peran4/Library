package com.library.library_system.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Cienki wrapper na {@link JavaMailSender} Springa do wysyłania maili w plain text.
 *
 * <p><b>Konfiguracja:</b> Auto-konfiguracja mail Spring Boot pobiera ustawienia SMTP
 * z {@code application.yaml} (Mailtrap sandbox w development). Nie jest wymagana ręczna
 * definicja beana {@code JavaMailSender}.
 *
 * <p><b>Format wiadomości:</b> Używa {@link SimpleMailMessage} — tylko plain text,
 * bez HTML ani załączników.
 *
 * <p><b>Obsługa błędów:</b> Jeśli konfiguracja SMTP jest błędna (zły host, port lub
 * dane uwierzytelniające), {@code JavaMailSender#send()} domyślnie połyka wyjątek
 * wewnętrznie i mail ginie bezgłośnie. Żaden wyjątek nie propaguje do wywołującego —
 * wysłane maile mogą zostać utracone bez żadnego widocznego błędu w logach aplikacji.
 *
 * <p><b>Wywołujący:</b>
 * <ul>
 *   <li>{@link BorrowService} — wysyła e-mail z potwierdzeniem wypożyczenia</li>
 *   <li>{@code BorrowScheduler} — wysyła e-maile z przypomnieniami o przetrzymanych
 *       i zbliżających się terminach</li>
 * </ul>
 */
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Wysyła maila w plain text przez skonfigurowany serwer SMTP.
     *
     * @param to      adres email odbiorcy
     * @param subject temat wiadomości
     * @param text    treść wiadomości w plain text
     */
    public void sendSimpleEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}
