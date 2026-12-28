package com.bhanu.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bhanu.studentmanagement.exception.DuplicateEmailException;
import com.bhanu.studentmanagement.exception.StudentNotFoundException;
import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.service.StudentService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentService();
    }

    @Test
    void shouldCreateStudentsWithIncrementingIds() {
        Student first = studentService.createStudent(
                new Student(null, "  Aarav Sharma  ", "Computer Science", "aarav@example.com", 88.5));
        Student second = studentService.createStudent(
                new Student(null, "Priya Nair", "Electronics", "priya@example.com", 91.0));

        assertEquals(1L, first.getStudentId());
        assertEquals("Aarav Sharma", first.getStudentName());
        assertEquals(2L, second.getStudentId());
        assertEquals(2, studentService.getAllStudents().size());
    }

    @Test
    void shouldRejectDuplicateEmailIgnoringCase() {
        studentService.createStudent(
                new Student(null, "Aarav Sharma", "CSE", "aarav@example.com", 80.0));

        assertThrows(DuplicateEmailException.class, () ->
                studentService.createStudent(
                        new Student(null, "Another Student", "IT", "AARAV@EXAMPLE.COM", 75.0)));
    }

    @Test
    void shouldFindExistingStudentAndThrowForMissingId() {
        Student created = studentService.createStudent(
                new Student(null, "Kiran Rao", "Mechanical", "kiran@example.com", 72.0));

        Student found = studentService.getStudentById(created.getStudentId());
        assertEquals("Kiran Rao", found.getStudentName());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(999L));
    }

    @Test
    void shouldUpdateStudentAndAllowKeepingOwnEmail() {
        Student created = studentService.createStudent(
                new Student(null, "Sneha Reddy", "CSE", "sneha@example.com", 84.0));

        Student updated = studentService.updateStudent(
                created.getStudentId(),
                new Student(null, "Sneha Reddy", "AI & DS", "sneha@example.com", 95.5));

        assertEquals(created.getStudentId(), updated.getStudentId());
        assertEquals("AI & DS", updated.getDepartment());
        assertEquals(95.5, updated.getMarks());
    }

    @Test
    void shouldRejectUpdateUsingAnotherStudentsEmail() {
        studentService.createStudent(
                new Student(null, "Student One", "CSE", "one@example.com", 80.0));
        Student second = studentService.createStudent(
                new Student(null, "Student Two", "ECE", "two@example.com", 85.0));

        assertThrows(DuplicateEmailException.class, () ->
                studentService.updateStudent(
                        second.getStudentId(),
                        new Student(null, "Student Two", "ECE", "ONE@example.com", 86.0)));
    }

    @Test
    void shouldDeleteExistingStudentAndThrowWhenDeletingMissingId() {
        Student created = studentService.createStudent(
                new Student(null, "Vikram Das", "Civil", "vikram@example.com", 68.0));

        studentService.deleteStudent(created.getStudentId());
        List<Student> remaining = studentService.getAllStudents();
        assertTrue(remaining.isEmpty());

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(created.getStudentId()));
    }
}

