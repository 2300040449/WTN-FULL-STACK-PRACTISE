package com.bhanu.day03;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bhanu.day03.model.Address;
import com.bhanu.day03.model.Course;
import com.bhanu.day03.model.Department;
import com.bhanu.day03.model.Student;
import com.bhanu.day03.repository.CourseRepository;
import com.bhanu.day03.repository.DepartmentRepository;
import com.bhanu.day03.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DataJpaTest
class Day03AdvancedJpaTest {

    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;

    @Test
    void shouldSupportPaginationSortingRelationshipsAndJpql() {
        Department cse = deptRepo.save(new Department("CSE"));
        Department ece = deptRepo.save(new Department("ECE"));
        Course javaCourse = courseRepo.save(new Course("Java Full Stack"));
        Course sqlCourse = courseRepo.save(new Course("SQL & Databases"));

        Student s1 = new Student("Aarav", "aarav@ex.com", 88.0, new Address("1 Main", "Hyderabad", "TS", "500001"), cse);
        s1.getCourses().add(javaCourse);
        s1.getCourses().add(sqlCourse);
        Student s2 = new Student("Zara", "zara@ex.com", 95.0, new Address("2 Oak", "Bengaluru", "KA", "560001"), cse);
        s2.getCourses().add(javaCourse);
        Student s3 = new Student("Priya", "priya@ex.com", 79.0, new Address("3 Elm", "Chennai", "TN", "600001"), ece);

        studentRepo.saveAll(List.of(s1, s2, s3));

        Page<Student> page = studentRepo.findByDepartmentName("CSE", PageRequest.of(0, 1, Sort.by("studentName").ascending()));
        assertEquals(2, page.getTotalElements());
        assertEquals("Aarav", page.getContent().get(0).getStudentName());

        List<Student> topScorers = studentRepo.findTopScorers(85.0);
        assertEquals(2, topScorers.size());
        assertEquals("Zara", topScorers.get(0).getStudentName());

        assertEquals(91.5, studentRepo.findAverageMarksByDepartment("CSE"));
    }
}
