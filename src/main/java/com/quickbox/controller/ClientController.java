package com.quickbox.controller;

import com.quickbox.model.*;
import com.quickbox.repository.*;
import com.quickbox.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/client")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('CLIENT')")
public class ClientController {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CodLedgerRepository codLedgerRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long clientId = jwtUtil.extractUserId(token);
        User client = userRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found"));
        
        Order order = new Order();
        order.setClient(client);
        order.setPickupAddress((String) request.get("pickupAddress"));
        order.setDeliveryAddress((String) request.get("deliveryAddress"));
        order.setReceiverName((String) request.get("receiverName"));
        order.setReceiverPhone((String) request.get("receiverPhone"));
        order.setPackageDescription((String) request.get("packageDescription"));
        
        if (request.get("packageWeight") != null) {
            order.setPackageWeight(Double.parseDouble(request.get("packageWeight").toString()));
        }
        
        if (request.get("codAmount") != null) {
            order.setCodAmount(Double.parseDouble(request.get("codAmount").toString()));
        }
        
        order.setStatus(OrderStatus.CREATED);
        order = orderRepository.save(order);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("order", order);
        response.put("trackingCode", order.getTrackingCode());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getMyOrders(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long clientId = jwtUtil.extractUserId(token);
        User client = userRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found"));
        
        List<Order> orders = orderRepository.findByClient(client);
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/cod/summary")
    public ResponseEntity<Map<String, Object>> getCodSummary(
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            HttpServletRequest request) {
        
        String token = request.getHeader("Authorization").substring(7);
        Long clientId = jwtUtil.extractUserId(token);
        User client = userRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("Client not found"));
        
        List<CodLedger> codEntries;
        if (from != null && to != null) {
            codEntries = codLedgerRepository.findByClientAndCreatedAtBetween(client, from, to);
        } else {
            codEntries = codLedgerRepository.findByClient(client);
        }
        
        double collected = codEntries.stream()
            .filter(e -> e.getStatus() == CodStatus.COLLECTED)
            .mapToDouble(CodLedger::getAmount)
            .sum();
        
        double pendingRemittance = codEntries.stream()
            .filter(e -> e.getStatus() == CodStatus.PENDING_REMITTANCE)
            .mapToDouble(CodLedger::getAmount)
            .sum();
        
        double remitted = codEntries.stream()
            .filter(e -> e.getStatus() == CodStatus.REMITTED)
            .mapToDouble(CodLedger::getAmount)
            .sum();
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("collected", collected);
        summary.put("pendingRemittance", pendingRemittance);
        summary.put("remitted", remitted);
        summary.put("total", collected);
        summary.put("entries", codEntries);
        
        return ResponseEntity.ok(summary);
    }
}


