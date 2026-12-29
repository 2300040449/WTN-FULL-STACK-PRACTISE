package com.bhanu.day02;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bhanu.day02.model.Student;
import com.bhanu.day02.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @Test
    void shouldSupportCrudAndCustomFinderMethods() {
        Student s1 = repository.save(new Student(null, "Aarav Sharma", "CSE", "aarav@example.com", 88.5));
        repository.save(new Student(null, "Priya Nair", "ECE", "priya@example.com", 92.0));
        repository.save(new Student(null, "Rohan Verma", "CSE", "rohan@example.com", 72.0));

        assertEquals(3, repository.findAll().size());
        assertTrue(repository.findById(s1.getStudentId()).isPresent());
        assertEquals(2, repository.findByDepartment("CSE").size());
        assertEquals(1, repository.findByStudentName("Priya Nair").size());
        assertEquals(2, repository.findByMarksGreaterThan(80.0).size());

        repository.deleteById(s1.getStudentId());
        assertEquals(2, repository.findAll().size());
    }
}
