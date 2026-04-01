package com.demo.xerodemo.controller;

import com.demo.xerodemo.service.XeroService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/xero")
public class XeroController {

    private final XeroService xeroService;

    public XeroController(XeroService xeroService) {
        this.xeroService = xeroService;
    }

    @GetMapping("/contacts")
    public ResponseEntity<JsonNode> getContacts() {
        return ResponseEntity.ok(xeroService.getContacts());
    }

    @GetMapping("/invoices")
    public ResponseEntity<JsonNode> getInvoices() {
        return ResponseEntity.ok(xeroService.getInvoices());
    }

    @GetMapping("/accounts")
    public ResponseEntity<JsonNode> getAccounts() {
        return ResponseEntity.ok(xeroService.getAccounts());
    }
}