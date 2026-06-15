package com.library.library_system.controller;

import com.library.library_system.TestcontainersConfiguration;
import com.library.library_system.dto.LoginRequest;
import com.library.library_system.dto.LoginResponse;
import com.library.library_system.dto.RegisterRequest;
import com.library.library_system.dto.RegisterResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
/** Integration tests for AuthController using TestRestTemplate with Testcontainers. Tests: register (201, creates USER), duplicateEmail (400), login (200, returns non-empty JWT token), wrongPassword (4xx). */
class AuthControllerIT {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void register_shouldCreateUser() {
        RegisterRequest request = new RegisterRequest("Test User", "testuser@example.com", "password123");

        ResponseEntity<RegisterResponse> response = restTemplate.postForEntity(
                "/api/auth/register", request, RegisterResponse.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("testuser@example.com", response.getBody().email());
        assertEquals("USER", response.getBody().role().name());
    }

    @Test
    void register_shouldRejectDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("Test User", "duplicate@example.com", "password123");

        restTemplate.postForEntity("/api/auth/register", request, RegisterResponse.class);

        ResponseEntity<String> second = restTemplate.postForEntity(
                "/api/auth/register", request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, second.getStatusCode());
    }

    @Test
    void login_shouldReturnToken() {
        RegisterRequest regReq = new RegisterRequest("Login Test", "login@example.com", "password123");
        restTemplate.postForEntity("/api/auth/register", regReq, RegisterResponse.class);

        LoginRequest loginReq = new LoginRequest("login@example.com", "password123");
        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                "/api/auth/login", loginReq, LoginResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().token());
        assertFalse(response.getBody().token().isEmpty());
    }

    @Test
    void login_shouldRejectWrongPassword() {
        RegisterRequest regReq = new RegisterRequest("User", "wrongpass@example.com", "password123");
        restTemplate.postForEntity("/api/auth/register", regReq, RegisterResponse.class);

        LoginRequest loginReq = new LoginRequest("wrongpass@example.com", "wrongpassword");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/auth/login", loginReq, String.class);

        assertTrue(response.getStatusCode().is4xxClientError());
    }
}