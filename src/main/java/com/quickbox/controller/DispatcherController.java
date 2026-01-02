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
@RequestMapping("/api/dispatch")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('DISPATCHER') or hasRole('ADMIN')")
public class DispatcherController {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getOrders(@RequestParam(required = false) OrderStatus status) {
        List<Order> orders;
        if (status != null) {
            orders = orderRepository.findByStatus(status);
        } else {
            orders = orderRepository.findByStatus(OrderStatus.CREATED);
        }
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/riders")
    public ResponseEntity<List<User>> getAvailableRiders(
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String zone) {
        
        List<User> riders;
        if (zone != null) {
            riders = userRepository.findByRoleAndZone(Role.RIDER, zone);
        } else {
            riders = userRepository.findByRoleAndActiveTrue(Role.RIDER);
        }
        
        if (available != null && available) {
            // Filter by online status or active tasks
            riders = riders.stream()
                .filter(rider -> rider.getOnline() != null && rider.getOnline() ||
                    taskRepository.findByRiderAndStatusIn(rider, 
                        List.of(TaskStatus.ASSIGNED, TaskStatus.PICKED_UP, TaskStatus.IN_TRANSIT)).isEmpty())
                .toList();
        }
        
        return ResponseEntity.ok(riders);
    }
    
    @PostMapping("/assign")
    public ResponseEntity<Map<String, Object>> assignRider(
            @RequestBody Map<String, Long> request,
            HttpServletRequest httpRequest) {
        
        Long orderId = request.get("orderId");
        Long riderId = request.get("riderId");
        
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        User rider = userRepository.findById(riderId)
            .orElseThrow(() -> new RuntimeException("Rider not found"));
        
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new RuntimeException("Order is not in CREATED status");
        }
        
        // Update order
        order.setRider(rider);
        order.setStatus(OrderStatus.ASSIGNED);
        order.setAssignedAt(LocalDateTime.now());
        orderRepository.save(order);
        
        // Create task
        Task task = new Task();
        task.setOrder(order);
        task.setRider(rider);
        task.setStatus(TaskStatus.ASSIGNED);
        taskRepository.save(task);
        
        // Get dispatcher info for audit
        String token = httpRequest.getHeader("Authorization").substring(7);
        String dispatcherEmail = jwtUtil.extractEmail(token);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Order assigned successfully");
        response.put("order", order);
        response.put("task", task);
        response.put("assignedBy", dispatcherEmail);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/live")
    public ResponseEntity<List<Order>> getLiveOrders() {
        List<OrderStatus> liveStatuses = List.of(
            OrderStatus.ASSIGNED,
            OrderStatus.PICKED_UP,
            OrderStatus.IN_TRANSIT,
            OrderStatus.OUT_FOR_DELIVERY
        );
        List<Order> orders = orderRepository.findByStatusIn(liveStatuses);
        return ResponseEntity.ok(orders);
    }
}


