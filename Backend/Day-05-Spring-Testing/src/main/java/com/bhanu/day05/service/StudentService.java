package com.bhanu.day05.service;

import com.bhanu.day05.model.Student;
import com.bhanu.day05.repository.StudentRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student create(Student student) {
        return repository.save(student);
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new NoSuchElementException("Student not found: " + id);
        }
        repository.deleteById(id);
    }
}
