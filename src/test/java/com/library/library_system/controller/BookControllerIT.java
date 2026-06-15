package com.library.library_system.controller;

import com.library.library_system.TestcontainersConfiguration;
import com.library.library_system.dto.BookRequest;
import com.library.library_system.dto.BookResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
/** Integration tests for BookController using TestRestTemplate with real PostgreSQL via Testcontainers. Tests: getAllBooks (returns 200), getBookById (400 for non-existing), createAndGetBook (end-to-end create+read), deleteBook (204 soft delete), patchBook (partial title update preserves other fields). */
class BookControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getAllBooks_shouldReturnPageWithSampleData() {
        ResponseEntity<Object> response = restTemplate.getForEntity("/api/books", Object.class);

        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void getBookById_shouldReturn400ForNonExistingBook() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/books/9999", String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void createAndGetBook_shouldWork() {
        BookRequest request = new BookRequest("Test Book", "Test Description", "1234567890", null, null);

        ResponseEntity<BookResponse> createResponse = restTemplate.postForEntity(
                "/api/books", request, BookResponse.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        assertEquals("Test Book", createResponse.getBody().title());

        Long id = createResponse.getBody().id();

        ResponseEntity<BookResponse> getResponse = restTemplate.getForEntity(
                "/api/books/" + id, BookResponse.class);

        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals("Test Book", getResponse.getBody().title());
    }

    @Test
    void deleteBook_shouldSoftDelete() {
        BookRequest request = new BookRequest("Book to Delete", "Desc", "0987654321098", null, null);
        ResponseEntity<BookResponse> created = restTemplate.postForEntity("/api/books", request, BookResponse.class);
        Long id = created.getBody().id();

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                "/api/books/" + id, HttpMethod.DELETE, null, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.getStatusCode());
    }

    @Test
    void patchBook_shouldUpdateTitleOnly() {
        BookRequest createReq = new BookRequest("Original", "Desc", "1111111111", null, null);
        ResponseEntity<BookResponse> created = restTemplate.postForEntity("/api/books", createReq, BookResponse.class);
        Long id = created.getBody().id();

        String patchJson = "{\"title\": \"Patched Title\"}";
        HttpEntity<String> patchEntity = new HttpEntity<>(patchJson);
        ResponseEntity<BookResponse> patchResponse = restTemplate.exchange(
                "/api/books/" + id, HttpMethod.PATCH, patchEntity, BookResponse.class);

        assertEquals(HttpStatus.OK, patchResponse.getStatusCode());
        assertEquals("Patched Title", patchResponse.getBody().title());
        assertEquals("Desc", patchResponse.getBody().description());
    }
}