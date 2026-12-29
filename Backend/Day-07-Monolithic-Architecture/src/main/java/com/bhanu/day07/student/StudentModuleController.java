package com.bhanu.day07.student;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
public class StudentModuleController {
    @GetMapping
    public List<String> students() {
        return List.of("Aarav Sharma (CSE)", "Priya Nair (ECE)");
    }
}
