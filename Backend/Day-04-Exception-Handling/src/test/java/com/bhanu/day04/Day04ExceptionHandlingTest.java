package com.bhanu.day04;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhanu.day04.controller.StudentValidationController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentValidationController.class)
class Day04ExceptionHandlingTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void shouldHandleValidationDuplicateAndNotFound() throws Exception {
        mockMvc.perform(get("/students/999")).andExpect(status().isNotFound());

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"\",\"email\":\"bad\",\"marks\":150}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());

        String valid = "{\"studentName\":\"Aarav\",\"email\":\"aarav@example.com\",\"marks\":85}";
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isConflict());
    }
}
