package com.quickbox.controller;

import com.quickbox.dto.QuoteRequestDTO;
import com.quickbox.model.QuoteRequest;
import com.quickbox.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quotes")
@CrossOrigin(origins = "*")
public class QuoteController {
    
    @Autowired
    private QuoteService quoteService;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createQuoteRequest(@Valid @RequestBody QuoteRequestDTO quoteDTO) {
        QuoteRequest quoteRequest = quoteService.createQuoteRequest(quoteDTO);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Quote request submitted successfully");
        response.put("data", quoteRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllQuoteRequests() {
        List<QuoteRequest> quotes = quoteService.getAllQuoteRequests();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", quotes);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getQuoteRequestsByStatus(@PathVariable String status) {
        QuoteRequest.QuoteStatus quoteStatus = QuoteRequest.QuoteStatus.valueOf(status.toUpperCase());
        List<QuoteRequest> quotes = quoteService.getQuoteRequestsByStatus(quoteStatus);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", quotes);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getQuoteRequestById(@PathVariable Long id) {
        QuoteRequest quoteRequest = quoteService.getQuoteRequestById(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", quoteRequest);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateQuoteStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        QuoteRequest.QuoteStatus quoteStatus = QuoteRequest.QuoteStatus.valueOf(status.toUpperCase());
        QuoteRequest quoteRequest = quoteService.updateQuoteStatus(id, quoteStatus);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Quote status updated successfully");
        response.put("data", quoteRequest);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteQuoteRequest(@PathVariable Long id) {
        quoteService.deleteQuoteRequest(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Quote request deleted successfully");
        return ResponseEntity.ok(response);
    }
}



