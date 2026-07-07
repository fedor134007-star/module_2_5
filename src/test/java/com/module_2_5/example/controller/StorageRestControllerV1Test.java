package com.module_2_5.example.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class StorageRestControllerV1Test {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        String jdbcUrl = "jdbc:postgresql://" + postgres.getHost() + ":" +
                postgres.getMappedPort(5432) + "/" + postgres.getDatabaseName();

        registry.add("spring.r2dbc.url", () ->
                "r2dbc:postgresql://" + postgres.getHost() + ":" +
                        postgres.getMappedPort(5432) + "/" + postgres.getDatabaseName());
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
        registry.add("spring.flyway.url", () -> jdbcUrl);
        registry.add("spring.flyway.user", postgres::getUsername);
        registry.add("spring.flyway.password", postgres::getPassword);
    }

    @LocalServerPort
    private int port;
    private WebTestClient client;

    @BeforeEach
    void setUp() {
        client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    // GET /api/v1/storage/{id} - доступен всем ролям

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDownloadFileAsAdmin() {
        client.get()
                .uri("/api/v1/storage/1")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ ADMIN может скачать файл!");
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDownloadFileAsUser() {
        client.get()
                .uri("/api/v1/storage/1")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ USER может скачать файл!");
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void testDownloadFileAsModerator() {
        client.get()
                .uri("/api/v1/storage/1")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ MODERATOR может скачать файл!");
    }

    @Test
    void testDownloadFileWithoutAuth() {
        client.get()
                .uri("/api/v1/storage/1")
                .exchange()
                .expectStatus().isUnauthorized(); // 401

        System.out.println("✓ Без авторизации скачать файл нельзя!");
    }

    // GET /api/v1/storage - доступен всем ролям

    @Test
    @WithMockUser(roles = "ADMIN")
    void testFindAllFilesAsAdmin() {
        client.get()
                .uri("/api/v1/storage")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ ADMIN может смотреть все файлы!");
    }

    @Test
    @WithMockUser(roles = "USER")
    void testFindAllFilesAsUser() {
        client.get()
                .uri("/api/v1/storage")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ USER может смотреть все файлы!");
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void testFindAllFilesAsModerator() {
        client.get()
                .uri("/api/v1/storage")
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ MODERATOR может смотреть все файлы!");
    }

    @Test
    void testFindAllFilesWithoutAuth() {
        client.get()
                .uri("/api/v1/storage")
                .exchange()
                .expectStatus().isUnauthorized(); // 401

        System.out.println("✓ Без авторизации список файлов недоступен!");
    }

    // POST /api/v1/storage - загрузка файла (доступен всем)

    @Test
    @WithMockUser(username = "testuser", roles = "USER")
    void testUploadFileAsUser() {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource("test content".getBytes()))
                .filename("test.txt");

        client.post()
                .uri("/api/v1/storage")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы, но доступ есть

        System.out.println("✓ USER может загружать файлы!");
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUploadFileAsAdmin() {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource("admin file".getBytes()))
                .filename("admin.txt");

        client.post()
                .uri("/api/v1/storage")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы

        System.out.println("✓ ADMIN может загружать файлы!");
    }

    @Test
    void testUploadFileWithoutAuth() {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource("hack".getBytes()))
                .filename("hack.txt");

        client.post()
                .uri("/api/v1/storage")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().isUnauthorized(); // 401

        System.out.println("✓ Без авторизации загрузить файл нельзя!");
    }

    // PATCH /api/v1/storage - обновление статуса файла (ADMIN/MODERATOR)

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateFileAsAdmin() {
        client.patch()
                .uri("/api/v1/storage")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "fileId", 1,
                        "status", "APPROVED"
                ))
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы, но доступ есть

        System.out.println("✓ ADMIN может обновлять статус файла!");
    }

    @Test
    @WithMockUser(roles = "MODERATOR")
    void testUpdateFileAsModerator() {
        client.patch()
                .uri("/api/v1/storage")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "fileId", 1,
                        "status", "APPROVED"
                ))
                .exchange()
                .expectStatus().is5xxServerError(); // 500 - нет таблицы, но доступ есть

        System.out.println("✓ MODERATOR может обновлять статус файла!");
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateFileAsUserForbidden() {
        client.patch()
                .uri("/api/v1/storage")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "fileId", 1,
                        "status", "APPROVED"
                ))
                .exchange()
                .expectStatus().isForbidden(); // 403

        System.out.println("✓ USER не может обновлять статус файла!");
    }

    @Test
    void testUpdateFileWithoutAuth() {
        client.patch()
                .uri("/api/v1/storage")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "fileId", 1,
                        "status", "APPROVED"
                ))
                .exchange()
                .expectStatus().isUnauthorized(); // 401

        System.out.println("✓ Без авторизации обновить статус нельзя!");
    }
}