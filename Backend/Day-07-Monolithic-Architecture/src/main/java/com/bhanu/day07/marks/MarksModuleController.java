package com.bhanu.day07.marks;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/marks")
public class MarksModuleController {
    @GetMapping
    public Map<String, Double> marks() {
        return Map.of("Aarav Sharma", 88.5, "Priya Nair", 92.0);
    }
}
