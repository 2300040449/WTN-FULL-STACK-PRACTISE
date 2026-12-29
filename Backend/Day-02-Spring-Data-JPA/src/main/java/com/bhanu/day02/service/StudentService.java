package com.bhanu.day02.service;

import com.bhanu.day02.model.Student;
import com.bhanu.day02.repository.StudentRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student save(Student student) {
        return repository.save(student);
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public Student findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found with id: " + id));
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public List<Student> findByDepartment(String department) {
        return repository.findByDepartment(department);
    }

    public List<Student> findByStudentName(String name) {
        return repository.findByStudentName(name);
    }

    public List<Student> findByMarksGreaterThan(Double marks) {
        return repository.findByMarksGreaterThan(marks);
    }
}
