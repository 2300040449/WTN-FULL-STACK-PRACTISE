package com.bhanu.studentmanagement;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhanu.studentmanagement.controller.StudentController;
import com.bhanu.studentmanagement.exception.DuplicateEmailException;
import com.bhanu.studentmanagement.exception.StudentNotFoundException;
import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.service.StudentService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void shouldReturnAllStudents() throws Exception {
        Student student = new Student(1L, "Aarav Sharma", "Computer Science", "aarav@example.com", 88.5);
        when(studentService.getAllStudents()).thenReturn(List.of(student));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(1))
                .andExpect(jsonPath("$[0].studentName").value("Aarav Sharma"))
                .andExpect(jsonPath("$[0].marks").value(88.5));
    }

    @Test
    void shouldReturnStudentById() throws Exception {
        Student student = new Student(1L, "Aarav Sharma", "Computer Science", "aarav@example.com", 88.5);
        when(studentService.getStudentById(1L)).thenReturn(student);

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("aarav@example.com"));
    }

    @Test
    void shouldReturn404WhenStudentNotFound() throws Exception {
        when(studentService.getStudentById(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }

    @Test
    void shouldCreateStudentWith201AndLocationHeader() throws Exception {
        Student created = new Student(1L, "Aarav Sharma", "Computer Science", "aarav@example.com", 88.5);
        when(studentService.createStudent(any(Student.class))).thenReturn(created);

        String body = """
                {
                  "studentName": "Aarav Sharma",
                  "department": "Computer Science",
                  "email": "aarav@example.com",
                  "marks": 88.5
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/students/1")))
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Aarav Sharma"));
    }

    @Test
    void shouldReturn400ForInvalidInput() throws Exception {
        String invalidBody = """
                {
                  "studentName": "",
                  "department": "",
                  "email": "not-an-email",
                  "marks": 120.0
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.studentName").exists())
                .andExpect(jsonPath("$.fieldErrors.department").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());
    }

    @Test
    void shouldReturn400ForNegativeMarks() throws Exception {
        String invalidBody = """
                {
                  "studentName": "Riya Patel",
                  "department": "IT",
                  "email": "riya@example.com",
                  "marks": -5.0
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());
    }

    @Test
    void shouldReturn409ForDuplicateEmail() throws Exception {
        when(studentService.createStudent(any(Student.class)))
                .thenThrow(new DuplicateEmailException("aarav@example.com"));

        String body = """
                {
                  "studentName": "Aarav Sharma",
                  "department": "Computer Science",
                  "email": "aarav@example.com",
                  "marks": 88.5
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("already exists")));
    }

    @Test
    void shouldUpdateStudent() throws Exception {
        Student updated = new Student(1L, "Aarav Sharma", "AI & DS", "aarav@example.com", 94.0);
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updated);

        String body = """
                {
                  "studentName": "Aarav Sharma",
                  "department": "AI & DS",
                  "email": "aarav@example.com",
                  "marks": 94.0
                }
                """;

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("AI & DS"))
                .andExpect(jsonPath("$.marks").value(94.0));
    }

    @Test
    void shouldDeleteStudent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Student deleted successfully"))
                .andExpect(jsonPath("$.studentId").value(1));
    }

    @Test
    void shouldReturn404WhenDeletingMissingStudent() throws Exception {
        doThrow(new StudentNotFoundException(55L)).when(studentService).deleteStudent(55L);

        mockMvc.perform(delete("/students/55"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn400ForInvalidIdType() throws Exception {
        mockMvc.perform(get("/students/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

