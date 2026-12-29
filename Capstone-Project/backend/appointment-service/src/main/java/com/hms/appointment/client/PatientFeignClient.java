package com.hms.appointment.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "patient-service", path = "/api/patients")
public interface PatientFeignClient {
    @GetMapping("/{id}")
    Map<String, Object> getPatientById(@PathVariable("id") Long id);
}
