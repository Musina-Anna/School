package ru.hogwarts.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJson;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@AutoConfigureJson
public class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;


    private final ObjectMapper objectMapper=new ObjectMapper();

    @MockitoBean
    private StudentService studentService;

    @Test
    void createStudentTest() throws Exception {
        Student student = new Student(null, "Harry", 11);
        Student saved = new Student(1L, "Harry", 11);

        when(studentService.createStudent(any(Student.class))).thenReturn(saved);

        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Harry"));
    }

    @Test
    void getStudentTest() throws Exception {
        when(studentService.getStudent(1L)).thenReturn(new Student(1L, "Hermione", 12));

        mockMvc.perform(get("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hermione"));
    }

    @Test
    void updateStudentTest() throws Exception {
        Student student = new Student(1L, "Ron", 12);
        when(studentService.updateStudent(any(Student.class))).thenReturn(student);

        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(12));
    }

    @Test
    void deleteStudentTest() throws Exception {
        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isOk());
    }


    @Test
    void getNonExistentStudentTest() throws Exception {
        // Говорим моку, что если попросят ID 999, верни null
        when(studentService.getStudent(999L)).thenReturn(null);

        mockMvc.perform(get("/student/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getStudentsByAgeTest() throws Exception {
        Student student1 = new Student(1L, "A", 10);
        Student student2 = new Student(2L, "B", 15);
        List<Student> students = List.of(student1, student2);

        when(studentService.getStudentsByAgeBetween(10, 15)).thenReturn(students);

        mockMvc.perform(get("/student/age?min=10&max=15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}