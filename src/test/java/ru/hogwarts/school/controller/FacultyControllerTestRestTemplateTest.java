package ru.hogwarts.school.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class FacultyControllerTestRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient; // Используем новый клиент

    @Autowired
    private FacultyRepository facultyRepository;

    private String baseUrl;

    @BeforeEach
    public void setUp() {
        baseUrl = "http://localhost:" + port + "/faculty";
        facultyRepository.deleteAll();
    }

    @Test
    void createFacultyTest() {
        Faculty faculty = new Faculty(null, "Gryffindor", "Red");

        restTestClient.post()
                .uri(baseUrl)
                .body(faculty)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Faculty.class)
                .value(saved -> {
                    assertNotNull(saved.getId());
                    assertEquals("Gryffindor", saved.getName());
                });
    }

    @Test
    void getFacultyTest() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Slytherin", "Green"));

        restTestClient.get()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Faculty.class)
                .value(found -> assertEquals("Slytherin", found.getName()));
    }

    @Test
    void updateFacultyTest() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Ravenclaw", "Blue"));
        saved.setColor("Dark Blue");

        restTestClient.put()
                .uri(baseUrl)
                .body(saved)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Faculty.class)
                .value(updated -> assertEquals("Dark Blue", updated.getColor()));
    }

    @Test
    void deleteFacultyTest() {
        Faculty saved = facultyRepository.save(new Faculty(null, "Hufflepuff", "Yellow"));

        restTestClient.delete()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isOk();

        // Проверяем, что удалилось
        restTestClient.get()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void getNonExistentFacultyTest() {
        restTestClient.get()
                .uri(baseUrl + "/9999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void searchFacultyTest() {
        facultyRepository.save(new Faculty(null, "Gryffindor", "Red"));

        restTestClient.get()
                .uri(baseUrl + "/search?query=gryff")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Faculty[].class)
                .value(faculties -> assertEquals(1, faculties.length));
    }
}