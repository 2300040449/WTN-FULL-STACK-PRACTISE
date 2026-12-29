package com.bhanu.studentmanagement;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhanu.studentmanagement.model.Student;
import com.bhanu.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    @Test
    void shouldPerformFullCrudFlowAgainstH2Database() throws Exception {
        String createJson = """
                {
                  "studentName": "Aarav Sharma",
                  "department": "Computer Science",
                  "email": "aarav.sharma@example.com",
                  "marks": 88.5
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/students/")))
                .andExpect(jsonPath("$.studentName").value("Aarav Sharma"));

        Long id = studentRepository.findAll().get(0).getStudentId();

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(id));

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("aarav.sharma@example.com"));

        String updateJson = """
                {
                  "studentName": "Aarav Sharma",
                  "department": "ECE",
                  "email": "aarav.sharma@example.com",
                  "marks": 94.0
                }
                """;

        mockMvc.perform(put("/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(id))
                .andExpect(jsonPath("$.department").value("ECE"))
                .andExpect(jsonPath("$.marks").value(94.0));

        mockMvc.perform(delete("/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(id));

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDuplicateEmailCaseInsensitively() throws Exception {
        studentRepository.save(new Student(null, "Priya Nair", "ECE", "priya.nair@example.com", 90.0));

        String duplicateJson = """
                {
                  "studentName": "Duplicate Priya",
                  "department": "CSE",
                  "email": "PRIYA.NAIR@EXAMPLE.COM",
                  "marks": 82.0
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn400ForInvalidPayloadAnd404ForMissingDelete() throws Exception {
        String invalidJson = """
                {
                  "studentName": " ",
                  "department": "ECE",
                  "email": "invalid-email",
                  "marks": 150.0
                }
                """;

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());

        mockMvc.perform(delete("/students/9999"))
                .andExpect(status().isNotFound());
    }
}
