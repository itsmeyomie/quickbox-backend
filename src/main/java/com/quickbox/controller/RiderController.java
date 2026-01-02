package com.quickbox.controller;

import com.quickbox.model.*;
import com.quickbox.repository.*;
import com.quickbox.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rider")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('RIDER')")
public class RiderController {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CodLedgerRepository codLedgerRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getTasks(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        Long riderId = jwtUtil.extractUserId(token);
        User rider = userRepository.findById(riderId)
            .orElseThrow(() -> new RuntimeException("Rider not found"));
        
        List<Task> tasks = taskRepository.findByRider(rider);
        return ResponseEntity.ok(tasks);
    }
    
    @PostMapping("/tasks/{id}/status")
    public ResponseEntity<Map<String, Object>> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        
        String statusStr = request.get("status");
        String remarks = request.get("remarks");
        String location = request.get("location");
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long riderId = jwtUtil.extractUserId(token);
        
        if (!task.getRider().getId().equals(riderId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        TaskStatus newStatus = TaskStatus.valueOf(statusStr);
        OrderStatus orderStatus = mapTaskStatusToOrderStatus(newStatus);
        
        // Validate status transition
        if (!isValidTransition(task.getStatus(), newStatus)) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid status transition"));
        }
        
        task.setStatus(newStatus);
        task.setRemarks(remarks);
        task.setLocation(location);
        task.setUpdatedAt(LocalDateTime.now());
        taskRepository.save(task);
        
        // Update order status
        Order order = task.getOrder();
        order.setStatus(orderStatus);
        
        if (newStatus == TaskStatus.PICKED_UP) {
            order.setPickedUpAt(LocalDateTime.now());
        } else if (newStatus == TaskStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        } else if (newStatus == TaskStatus.FAILED) {
            order.setFailureReason(remarks);
        }
        
        orderRepository.save(order);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("task", task);
        response.put("order", order);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tasks/{id}/pod")
    public ResponseEntity<Map<String, Object>> uploadPOD(
            @PathVariable Long id,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam String receiverName,
            @RequestParam(required = false) String receiverPhone,
            @RequestParam(required = false) String notes,
            HttpServletRequest httpRequest) {
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long riderId = jwtUtil.extractUserId(token);
        
        if (!task.getRider().getId().equals(riderId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        Order order = task.getOrder();
        
        // In production, save file to storage and get path
        String filePath = file != null ? "/uploads/pod/" + file.getOriginalFilename() : null;
        
        order.setPodFilePath(filePath);
        order.setPodReceiverName(receiverName);
        order.setPodReceiverPhone(receiverPhone);
        order.setPodNotes(notes);
        orderRepository.save(order);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "POD uploaded successfully");
        response.put("order", order);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/tasks/{id}/cod")
    public ResponseEntity<Map<String, Object>> recordCOD(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Task not found"));
        
        String token = httpRequest.getHeader("Authorization").substring(7);
        Long riderId = jwtUtil.extractUserId(token);
        
        if (!task.getRider().getId().equals(riderId)) {
            return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
        }
        
        Order order = task.getOrder();
        
        if (order.getCodAmount() == null || order.getCodAmount() == 0) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Order is not COD"));
        }
        
        Double amount = Double.parseDouble(request.get("amount").toString());
        String paymentMethod = (String) request.get("paymentMethod");
        String mpesaCode = (String) request.get("mpesaCode");
        
        // Create COD ledger entry
        CodLedger codLedger = new CodLedger();
        codLedger.setOrder(order);
        codLedger.setRider(task.getRider());
        codLedger.setClient(order.getClient());
        codLedger.setAmount(amount);
        codLedger.setStatus(CodStatus.COLLECTED);
        codLedger.setPaymentMethod(paymentMethod);
        codLedger.setMpesaCode(mpesaCode);
        codLedger.setCollectedAt(LocalDateTime.now());
        codLedgerRepository.save(codLedger);
        
        // Update order
        order.setCodCollected(true);
        orderRepository.save(order);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "COD recorded successfully");
        response.put("codLedger", codLedger);
        
        return ResponseEntity.ok(response);
    }
    
    private OrderStatus mapTaskStatusToOrderStatus(TaskStatus taskStatus) {
        return switch (taskStatus) {
            case ASSIGNED -> OrderStatus.ASSIGNED;
            case PICKED_UP -> OrderStatus.PICKED_UP;
            case IN_TRANSIT -> OrderStatus.IN_TRANSIT;
            case ARRIVED -> OrderStatus.OUT_FOR_DELIVERY;
            case DELIVERED -> OrderStatus.DELIVERED;
            case FAILED -> OrderStatus.FAILED;
            case RETURNED -> OrderStatus.RETURNED;
        };
    }
    
    private boolean isValidTransition(TaskStatus current, TaskStatus next) {
        // Simple validation - can be enhanced
        return switch (current) {
            case ASSIGNED -> next == TaskStatus.PICKED_UP || next == TaskStatus.FAILED;
            case PICKED_UP -> next == TaskStatus.IN_TRANSIT || next == TaskStatus.RETURNED;
            case IN_TRANSIT -> next == TaskStatus.ARRIVED || next == TaskStatus.FAILED;
            case ARRIVED -> next == TaskStatus.DELIVERED || next == TaskStatus.FAILED;
            case DELIVERED, FAILED, RETURNED -> false;
        };
    }
}


