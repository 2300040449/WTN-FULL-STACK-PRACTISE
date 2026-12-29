package com.bhanu.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bhanu.studentmanagement.exception.DuplicateEmailException;
import com.bhanu.studentmanagement.exception.StudentNotFoundException;
import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.repository.StudentRepository;
import com.bhanu.studentmanagement.service.StudentService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldCreateStudentWithTrimmedFields() {
        Student request = new Student(99L, "  Aarav Sharma  ", "  Computer Science  ", "  aarav@example.com  ", 88.5);
        Student saved = new Student(1L, "Aarav Sharma", "Computer Science", "aarav@example.com", 88.5);

        when(studentRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(saved);

        Student result = studentService.createStudent(request);

        assertEquals(1L, result.getStudentId());
        assertEquals("Aarav Sharma", result.getStudentName());
        assertEquals("Computer Science", result.getDepartment());
        assertEquals("aarav@example.com", result.getEmail());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void shouldReturnAllStudents() {
        List<Student> list = List.of(
                new Student(1L, "Aarav Sharma", "CSE", "aarav@example.com", 88.5),
                new Student(2L, "Priya Nair", "ECE", "priya@example.com", 91.0));
        when(studentRepository.findAll()).thenReturn(list);

        List<Student> result = studentService.getAllStudents();

        assertEquals(2, result.size());
        verify(studentRepository).findAll();
    }

    @Test
    void shouldRejectDuplicateEmailIgnoringCase() {
        Student request = new Student(null, "Another Student", "IT", "AARAV@EXAMPLE.COM", 75.0);
        when(studentRepository.existsByEmailIgnoreCase("AARAV@EXAMPLE.COM")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> studentService.createStudent(request));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldFindExistingStudentAndThrowForMissingId() {
        Student student = new Student(1L, "Kiran Rao", "Mechanical", "kiran@example.com", 72.0);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        Student found = studentService.getStudentById(1L);
        assertEquals("Kiran Rao", found.getStudentName());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(999L));
    }

    @Test
    void shouldUpdateStudentAndPreserveId() {
        Student existing = new Student(1L, "Sneha Reddy", "CSE", "sneha@example.com", 84.0);
        Student request = new Student(null, "Sneha Reddy", "ECE", "sneha@example.com", 95.5);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmailIgnoreCaseAndStudentIdNot("sneha@example.com", 1L)).thenReturn(false);
        when(studentRepository.save(existing)).thenReturn(existing);

        Student updated = studentService.updateStudent(1L, request);

        assertEquals(1L, updated.getStudentId());
        assertEquals("ECE", updated.getDepartment());
        assertEquals(95.5, updated.getMarks());
        verify(studentRepository).save(existing);
    }

    @Test
    void shouldRejectUpdateUsingAnotherStudentsEmail() {
        Student existing = new Student(2L, "Student Two", "ECE", "two@example.com", 85.0);
        Student request = new Student(null, "Student Two", "ECE", "ONE@example.com", 86.0);

        when(studentRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(studentRepository.existsByEmailIgnoreCaseAndStudentIdNot("ONE@example.com", 2L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> studentService.updateStudent(2L, request));
        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    void shouldDeleteExistingStudentAndThrowWhenDeletingMissingId() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(studentRepository.existsById(999L)).thenReturn(false);

        studentService.deleteStudent(1L);
        verify(studentRepository).deleteById(1L);

        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(999L));
        verify(studentRepository, never()).deleteById(999L);
    }
}
