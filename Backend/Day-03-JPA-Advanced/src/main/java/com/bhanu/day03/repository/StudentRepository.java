package com.bhanu.day03.repository;

import com.bhanu.day03.model.Student;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Page<Student> findByDepartmentName(String departmentName, Pageable pageable);

    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopScorers(@Param("minMarks") Double minMarks);

    @Query("SELECT AVG(s.marks) FROM Student s WHERE s.department.name = :deptName")
    Double findAverageMarksByDepartment(@Param("deptName") String deptName);
}
