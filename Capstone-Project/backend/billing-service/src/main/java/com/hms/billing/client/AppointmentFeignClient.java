package com.hms.billing.client;

import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "appointment-service", path = "/api/appointments")
public interface AppointmentFeignClient {
    @GetMapping("/{id}")
    Map<String, Object> getAppointmentById(@PathVariable("id") Long id);
}
