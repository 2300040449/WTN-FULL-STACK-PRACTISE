package com.hms.appointment.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "doctor-service", path = "/api/doctors")
public interface DoctorFeignClient {
    @GetMapping("/{id}")
    Map<String, Object> getDoctorById(@PathVariable("id") Long id);
}
