# Library System — System Biblioteczny

Projekt REST API do zarządzania biblioteką — Spring Boot, PostgreSQL, JWT, Docker.

---

## Technologie

| Warstwa | Technologia |
|---|---|
| Java | 21 |
| Framework | Spring Boot |
| Build | Maven |
| Baza danych | PostgreSQL 16 |
| Migracje | Flyway |
| Security | Spring Security + JWT |
| Dokumentacja | Swagger / OpenAPI (springdoc) |
| Testy | JUnit 5, Mockito, Testcontainers |
| Kontenery | Docker + Docker Compose |
| Mail | JavaMailSender (Mailtrap sandbox) |

---

## Jak uruchomić

### Docker (zalecane)

```bash
docker compose up --build
```

Aplikacja dostępna pod `http://localhost:8080`, Swagger UI pod `http://localhost:8080/swagger-ui.html`.

### Lokalnie

1. Uruchom PostgreSQL 16 (np. przez `docker compose up db`)
2. Ustaw dane w `src/main/resources/application.yaml`
3. `./mvnw spring-boot:run`

---

## Konto administratora (seedowane automatycznie)

- **Email:** `admin@library.com`
- **Hasło:** `admin123`
- **Rola:** ADMIN

---

## Role i uprawnienia

| Rola | Uprawnienia |
|---|---|
| **GOŚĆ** (niezalogowany) | GET książki / autorzy / tagi, rejestracja, logowanie |
| **USER** (zalogowany) | To co gość + wypożyczanie, zwrot, lista swoich wypożyczeń |
| **ADMIN** | To co USER + POST/PUT/PATCH/DELETE książki, autorzy, tagi |

---

## Endpointy API

### Auth

| Metoda | Ścieżka | Opis | Dostęp |
|---|---|---|---|
| POST | `/api/auth/register` | Rejestracja użytkownika | GOŚĆ |
| POST | `/api/auth/login` | Logowanie, zwraca JWT | GOŚĆ |

### Książki

| Metoda | Ścieżka | Opis | Dostęp |
|---|---|---|---|
| GET | `/api/books` | Lista książek (filtry: `title`, `author`, `tag`, paginacja, sortowanie) | GOŚĆ |
| GET | `/api/books/{id}` | Szczegóły książki | GOŚĆ |
| POST | `/api/books` | Dodaj książkę | ADMIN |
| PUT | `/api/books/{id}` | Edytuj książkę | ADMIN |
| PATCH | `/api/books/{id}` | Częściowa edycja (title, description, isbn) | ADMIN |
| DELETE | `/api/books/{id}` | Soft-delete (ustawia `active = false`) | ADMIN |

### Autorzy

| Metoda | Ścieżka | Opis | Dostęp |
|---|---|---|---|
| GET | `/api/authors` | Lista autorów | GOŚĆ |
| GET | `/api/authors/{id}` | Szczegóły autora | GOŚĆ |
| POST | `/api/authors` | Dodaj autora | ADMIN |
| PUT | `/api/authors/{id}` | Edytuj autora | ADMIN |
| DELETE | `/api/authors/{id}` | Usuń autora | ADMIN |

### Tagi

| Metoda | Ścieżka | Opis | Dostęp |
|---|---|---|---|
| GET | `/api/tags` | Lista tagów | GOŚĆ |
| GET | `/api/tags/{id}` | Szczegóły tagu | GOŚĆ |
| POST | `/api/tags` | Dodaj tag | ADMIN |
| PUT | `/api/tags/{id}` | Edytuj tag | ADMIN |
| DELETE | `/api/tags/{id}` | Usuń tag | ADMIN |

### Wypożyczenia

| Metoda | Ścieżka | Opis | Dostęp |
|---|---|---|---|
| POST | `/api/borrows` | Wypożycz książkę (podajesz `bookId` i `borrowDays` 3–30) | USER |
| GET | `/api/borrows/my-active` | Lista moich aktywnych wypożyczeń | USER |
| POST | `/api/borrows/{id}/return` | Zwróć książkę | USER |

---

## Struktura projektu

```
src/main/java/com/library/library_system/
├── config/              # SecurityConfig, JwtAuthenticationFilter, OpenApiConfig
├── controller/          # REST kontrolery (Book, Author, Tag, Auth, Borrow)
├── dto/                 # Obiekty transferowe (Request/Response, Java records)
├── entity/              # Encje JPA (Book, Author, Tag, User, Borrow)
├── enums/               # BookStatus (AVAILABLE/BORROWED), Role (USER/ADMIN)
├── exception/           # GlobalExceptionHandler (@ControllerAdvice)
├── repository/          # Spring Data JPA repozytoria
├── scheduler/           # BorrowScheduler (@Scheduled)
├── service/             # Logika biznesowa (Book, Author, Tag, Auth, Borrow, JWT, Email)
└── LibrarySystemApplication.java

src/main/resources/db/migration/
├── V1__init_database.sql           # Tabele: users, authors, tags, books, book_authors, book_tags, borrows
├── V2__add_active_column_to_books.sql  # Soft delete
├── V3__insert_admin_user.sql       # Konto admina
└── V4__insert_sample_data.sql      # Dane testowe (5 książek, 6 autorów, 6 tagów)
```

---

## Przykładowe dane (seedowane)

**Książki:** 1984 (Orwell), Dune (Herbert), The Hobbit (Tolkien), Do Androids Dream of Electric Sheep? (Dick), The Way of Kings (Sanderson + Herbert)

**Tagi:** Fantasy, Science Fiction, Classic, Adventure, Dystopian, Philosophy

---

## Testy

```bash
# Wszystkie testy (unit + integracyjne z Testcontainers)
./mvnw test

# Tylko unit (Mockito)
./mvnw test -Dtest="*Test"

# Tylko integracyjne (Testcontainers)
./mvnw test -Dtest="*IT"
```

- **Unit:** `BookServiceTest`, `AuthServiceTest`, `BorrowServiceTest` (Mockito)
- **Integracyjne:** `BookControllerIT`, `AuthControllerIT` (Testcontainers + PostgreSQL)

---

## Uwagi

- **JWT:** Token ważny 24h. Wysyłany w nagłówku `Authorization: Bearer <token>`.
- **Soft delete:** DELETE na książce ustawia `active = false`. Historia wypożyczeń zachowana.
- **Przypomnienia mailowe:** Scheduler codziennie o 2:00 (spóźnione) i 8:00 (termin za ≤2 dni).
- **Mailtrap:** Używany sandbox Mailtrap do testów. Dane w `application.yaml`.
- **CORS:** Nie skonfigurowany — do dodania przed produkcją.
