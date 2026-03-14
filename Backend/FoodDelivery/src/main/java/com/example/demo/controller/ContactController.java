package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.ContactRequest;
import com.example.demo.service.ContactService;

@RestController
@RequestMapping("/api/contact")
public class ContactController {

    @Autowired
    private ContactService contactService;

    @PostMapping
    public ResponseEntity<String> submitContact(@RequestBody ContactRequest request) {
        contactService.processContact(request);
        return ResponseEntity.ok("Message received and email sent successfully!");
    }
}
