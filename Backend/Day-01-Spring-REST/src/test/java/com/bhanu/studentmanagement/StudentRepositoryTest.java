package com.bhanu.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void shouldSaveFindUpdateAndDeleteStudent() {
        Student saved = studentRepository.save(
                new Student(null, "Aarav Sharma", "CSE", "aarav@example.com", 88.5));

        assertNotNull(saved.getStudentId());
        assertEquals("Aarav Sharma", studentRepository.findById(saved.getStudentId()).orElseThrow().getStudentName());

        saved.setDepartment("ECE");
        saved.setMarks(92.0);
        studentRepository.saveAndFlush(saved);

        List<Student> all = studentRepository.findAll();
        assertEquals(1, all.size());
        assertEquals("ECE", all.get(0).getDepartment());
        assertEquals(92.0, all.get(0).getMarks());

        studentRepository.deleteById(saved.getStudentId());
        assertTrue(studentRepository.findAll().isEmpty());
    }

    @Test
    void shouldCheckDuplicateEmailCaseInsensitively() {
        Student first = studentRepository.saveAndFlush(
                new Student(null, "Priya Nair", "ECE", "priya.nair@example.com", 91.0));
        Student second = studentRepository.saveAndFlush(
                new Student(null, "Rohan Verma", "CSE", "rohan.verma@example.com", 84.0));

        assertTrue(studentRepository.existsByEmailIgnoreCase("PRIYA.NAIR@EXAMPLE.COM"));
        assertFalse(studentRepository.existsByEmailIgnoreCase("unknown@example.com"));
        assertFalse(studentRepository.existsByEmailIgnoreCaseAndStudentIdNot("PRIYA.NAIR@EXAMPLE.COM", first.getStudentId()));
        assertTrue(studentRepository.existsByEmailIgnoreCaseAndStudentIdNot("PRIYA.NAIR@EXAMPLE.COM", second.getStudentId()));
    }

    @Test
    void shouldEnforceUniqueEmailConstraintInDatabase() {
        studentRepository.saveAndFlush(
                new Student(null, "Student One", "CSE", "unique@example.com", 80.0));

        assertThrows(DataIntegrityViolationException.class, () ->
                studentRepository.saveAndFlush(
                        new Student(null, "Student Two", "IT", "unique@example.com", 75.0)));
    }
}
