package com.bhanu.day05;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bhanu.day05.model.Student;
import com.bhanu.day05.repository.StudentRepository;
import com.bhanu.day05.service.StudentService;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    void shouldCreateStudent() {
        Student s = new Student(1L, "Aarav", "CSE", 88.0);
        when(repository.save(s)).thenReturn(s);

        Student created = service.create(s);
        assertEquals("Aarav", created.name());
        verify(repository).save(s);
    }

    @Test
    void shouldRetrieveExistingStudent() {
        Student s = new Student(1L, "Priya", "ECE", 92.0);
        when(repository.findById(1L)).thenReturn(Optional.of(s));

        assertEquals("Priya", service.getById(1L).name());
        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowWhenStudentNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.getById(99L));
    }

    @Test
    void shouldDeleteExistingStudent() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Student(1L, "Aarav", "CSE", 88.0)));
        service.delete(1L);
        verify(repository).deleteById(1L);
    }
}
