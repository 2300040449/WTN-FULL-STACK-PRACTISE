package com.bhanu.day07.department;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/departments")
public class DepartmentModuleController {
    @GetMapping
    public List<String> departments() {
        return List.of("CSE", "ECE", "IT", "MECH");
    }
}
