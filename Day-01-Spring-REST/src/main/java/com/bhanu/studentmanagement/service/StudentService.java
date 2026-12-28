package com.bhanu.studentmanagement.service;

import com.bhanu.studentmanagement.exception.DuplicateEmailException;
import com.bhanu.studentmanagement.exception.StudentNotFoundException;
import com.bhanu.studentmanagement.model.Student;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final List<Student> students = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public synchronized List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public synchronized Student getStudentById(Long id) {
        return findByIdOrThrow(id);
    }

    public synchronized Student createStudent(Student request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (emailExists(normalizedEmail, null)) {
            throw new DuplicateEmailException(request.getEmail().trim());
        }

        Student student = new Student(
                idGenerator.getAndIncrement(),
                request.getStudentName().trim(),
                request.getDepartment().trim(),
                request.getEmail().trim(),
                request.getMarks());
        students.add(student);
        return student;
    }

    public synchronized Student updateStudent(Long id, Student request) {
        Student existing = findByIdOrThrow(id);
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (emailExists(normalizedEmail, id)) {
            throw new DuplicateEmailException(request.getEmail().trim());
        }

        existing.setStudentName(request.getStudentName().trim());
        existing.setDepartment(request.getDepartment().trim());
        existing.setEmail(request.getEmail().trim());
        existing.setMarks(request.getMarks());
        return existing;
    }

    public synchronized void deleteStudent(Long id) {
        Student existing = findByIdOrThrow(id);
        students.remove(existing);
    }

    private Student findByIdOrThrow(Long id) {
        return students.stream()
                .filter(student -> student.getStudentId().equals(id))
                .findFirst()
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private boolean emailExists(String normalizedEmail, Long excludeStudentId) {
        return students.stream().anyMatch(student -> {
            if (excludeStudentId != null && student.getStudentId().equals(excludeStudentId)) {
                return false;
            }
            return student.getEmail().trim().toLowerCase().equals(normalizedEmail);
        });
    }
}

