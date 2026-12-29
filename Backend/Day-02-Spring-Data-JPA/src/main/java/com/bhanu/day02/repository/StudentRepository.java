package com.bhanu.day02.repository;

import com.bhanu.day02.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByDepartment(String department);
    List<Student> findByStudentName(String studentName);
    List<Student> findByMarksGreaterThan(Double marks);
}
