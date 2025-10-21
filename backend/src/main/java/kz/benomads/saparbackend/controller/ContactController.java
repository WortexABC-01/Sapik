package kz.benomads.saparbackend.controller;

import jakarta.validation.Valid;
import kz.benomads.saparbackend.dto.ContactMessageRequest;
import kz.benomads.saparbackend.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> sendContactMessage(
            @RequestBody ContactMessageRequest request) {
        
        contactService.sendContactMessage(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Message sent successfully");
        
        return ResponseEntity.ok(response);
    }
} 