package com.hms.billing.controller;

import com.hms.billing.model.Invoice;
import com.hms.billing.service.BillingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/billing")
public class BillingController {
    private final BillingService service;

    public BillingController(BillingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Invoice> generate(@RequestBody Invoice invoice) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generate(invoice));
    }

    @GetMapping
    public List<Invoice> getAll() { return service.getAll(); }

    @GetMapping("/patient/{patientId}")
    public List<Invoice> byPatient(@PathVariable Long patientId) { return service.byPatient(patientId); }

    @PatchMapping("/{id}/pay")
    public Invoice markPaid(@PathVariable Long id) { return service.markPaid(id); }
}
