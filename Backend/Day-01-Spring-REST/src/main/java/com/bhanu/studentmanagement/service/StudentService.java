package com.bhanu.studentmanagement.service;

import com.bhanu.studentmanagement.exception.DuplicateEmailException;
import com.bhanu.studentmanagement.exception.StudentNotFoundException;
import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return findByIdOrThrow(id);
    }

    @Transactional
    public Student createStudent(Student request) {
        String trimmedEmail = request.getEmail().trim();
        if (studentRepository.existsByEmailIgnoreCase(trimmedEmail)) {
            throw new DuplicateEmailException(trimmedEmail);
        }

        Student student = new Student(
                null,
                request.getStudentName().trim(),
                request.getDepartment().trim(),
                trimmedEmail,
                request.getMarks());
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student request) {
        Student existing = findByIdOrThrow(id);
        String trimmedEmail = request.getEmail().trim();
        if (studentRepository.existsByEmailIgnoreCaseAndStudentIdNot(trimmedEmail, id)) {
            throw new DuplicateEmailException(trimmedEmail);
        }

        existing.setStudentName(request.getStudentName().trim());
        existing.setDepartment(request.getDepartment().trim());
        existing.setEmail(trimmedEmail);
        existing.setMarks(request.getMarks());
        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }

    private Student findByIdOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }
}
