package com.quickbox.controller;

import com.quickbox.dto.ContactDTO;
import com.quickbox.model.Contact;
import com.quickbox.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contacts")
@CrossOrigin(origins = "*")
public class ContactController {
    
    @Autowired
    private ContactService contactService;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createContact(@Valid @RequestBody ContactDTO contactDTO) {
        Contact contact = contactService.createContact(contactDTO);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Contact form submitted successfully");
        response.put("data", contact);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllContacts() {
        List<Contact> contacts = contactService.getAllContacts();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", contacts);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/unread")
    public ResponseEntity<Map<String, Object>> getUnreadContacts() {
        List<Contact> contacts = contactService.getUnreadContacts();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", contacts);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getContactById(@PathVariable Long id) {
        Contact contact = contactService.getContactById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", contact);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable Long id) {
        Contact contact = contactService.markAsRead(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Contact marked as read");
        response.put("data", contact);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteContact(@PathVariable Long id) {
        contactService.deleteContact(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Contact deleted successfully");
        return ResponseEntity.ok(response);
    }
}



