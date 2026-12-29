package com.bhanu.day07.course;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/courses")
public class CourseModuleController {
    @GetMapping
    public List<String> courses() {
        return List.of("CS101 - Java Full Stack", "EC201 - Digital Systems");
    }
}
