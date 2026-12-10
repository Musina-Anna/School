package ru.hogwarts.school.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
public class StudentControllerTestRestTemplateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private StudentRepository studentRepository;

    private String baseUrl;

    @BeforeEach
    public void setUp() {
        baseUrl = "http://localhost:" + port + "/student";
        studentRepository.deleteAll(); // Очищаем базу перед каждым тестом
    }


    @Test
    void createStudentTest() {
        Student student = new Student(null, "Harry", 11);

        restTestClient.post()
                .uri(baseUrl)
                .body(student)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Student.class)
                .value(savedStudent -> {
                    assertNotNull(savedStudent);
                    assertNotNull(savedStudent.getId());
                    assertEquals("Harry", savedStudent.getName());
                    assertEquals(11, savedStudent.getAge());
                });
    }


    @Test
    void getStudentTest() {

        Student saved = studentRepository.save(new Student(null, "Hermione", 12));

        restTestClient.get()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Student.class)
                .value(foundStudent -> {
                    assertNotNull(foundStudent);
                    assertEquals("Hermione", foundStudent.getName());
                });
    }


    @Test
    void updateStudentTest() {
        Student saved = studentRepository.save(new Student(null, "Ron", 11));
        saved.setAge(12); // Меняем возраст

        restTestClient.put()
                .uri(baseUrl)
                .body(saved)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Student.class)
                .value(updatedStudent -> {
                    assertNotNull(updatedStudent);
                    assertEquals(12, updatedStudent.getAge());
                });
    }


    @Test
    void deleteStudentTest() {
        Student saved = studentRepository.save(new Student(null, "Draco", 12));


        restTestClient.delete()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isOk();


        restTestClient.get()
                .uri(baseUrl + "/" + saved.getId())
                .exchange()
                .expectStatus().isNotFound();
    }


    @Test
    void getNonExistentStudentTest() {
        restTestClient.get()
                .uri(baseUrl + "/9999")
                .exchange()
                .expectStatus().isNotFound();
    }


    @Test
    void getStudentsByAgeTest() {
        // Сохраняем трех студентов с разным возрастом
        studentRepository.save(new Student(null, "A", 10));
        studentRepository.save(new Student(null, "B", 15));
        studentRepository.save(new Student(null, "C", 20));


        restTestClient.get()
                .uri(baseUrl + "/age?min=12&max=18")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Student[].class)
                .value(students -> {
                    assertNotNull(students);
                    assertEquals(1, students.length);
                    assertEquals("B", students[0].getName());
                });
    }
}