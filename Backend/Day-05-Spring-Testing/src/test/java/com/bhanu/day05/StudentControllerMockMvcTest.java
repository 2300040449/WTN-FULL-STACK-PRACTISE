package com.bhanu.day05;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhanu.day05.controller.StudentController;
import com.bhanu.day05.model.Student;
import com.bhanu.day05.service.StudentService;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerMockMvcTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private StudentService service;

    @Test
    void shouldPerformMockMvcRestChecks() throws Exception {
        Student s = new Student(1L, "Aarav", "CSE", 88.0);
        when(service.create(any(Student.class))).thenReturn(s);
        when(service.getAll()).thenReturn(List.of(s));
        when(service.getById(1L)).thenReturn(s);
        when(service.getById(99L)).thenThrow(new NoSuchElementException("Student not found: 99"));
        doNothing().when(service).delete(1L);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"Aarav\",\"department\":\"CSE\",\"marks\":88.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Aarav"));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].department").value("CSE"));

        mockMvc.perform(get("/students/1")).andExpect(status().isOk());
        mockMvc.perform(get("/students/99")).andExpect(status().isNotFound());
        mockMvc.perform(delete("/students/1")).andExpect(status().isNoContent());
    }
}
