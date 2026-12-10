package ru.hogwarts.school.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import ru.hogwarts.school.model.Student;

public interface StudentRepository extends JpaRepository<Student,Long> {
    List<Student>findByAgeBetween(int min,int max);
}
