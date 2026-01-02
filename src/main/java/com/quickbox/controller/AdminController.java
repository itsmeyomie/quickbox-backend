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
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CodLedgerRepository codLedgerRepository;
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/kpis")
    public ResponseEntity<Map<String, Object>> getKPIs() {
        Map<String, Object> kpis = new HashMap<>();
        
        // Total Orders
        long totalOrders = orderRepository.count();
        kpis.put("totalOrders", totalOrders);
        
        // Delivered
        long delivered = orderRepository.countByStatus(OrderStatus.DELIVERED);
        kpis.put("delivered", delivered);
        
        // Failed (FAILED, RETURNED, CANCELLED)
        long failed = orderRepository.countByStatusIn(
            List.of(OrderStatus.FAILED, OrderStatus.RETURNED, OrderStatus.CANCELLED)
        );
        kpis.put("failed", failed);
        
        // COD Pending (delivered COD orders where payment not settled)
        List<CodLedger> codPending = codLedgerRepository.findByStatus(CodStatus.PENDING_REMITTANCE);
        double codPendingAmount = codPending.stream()
            .mapToDouble(CodLedger::getAmount)
            .sum();
        kpis.put("codPending", codPendingAmount);
        kpis.put("codPendingCount", codPending.size());
        
        // Riders Active (online or seen in last 30 minutes or has active tasks)
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
        List<User> activeRiders = userRepository.findByRoleAndActiveTrue(Role.RIDER);
        long ridersActive = activeRiders.stream()
            .filter(rider -> rider.getOnline() != null && rider.getOnline() ||
                    (rider.getLastSeen() != null && rider.getLastSeen().isAfter(thirtyMinutesAgo)) ||
                    !taskRepository.findByRiderAndStatusIn(rider, 
                        List.of(TaskStatus.ASSIGNED, TaskStatus.PICKED_UP, TaskStatus.IN_TRANSIT)).isEmpty())
            .count();
        kpis.put("ridersActive", ridersActive);
        
        return ResponseEntity.ok(kpis);
    }
    
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers(@RequestParam(required = false) Role role) {
        List<User> users;
        if (role != null) {
            users = userRepository.findByRole(role);
        } else {
            users = userRepository.findAll();
        }
        return ResponseEntity.ok(users);
    }
    
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user, HttpServletRequest request) {
        // Only admin can create admins
        if (user.getRole() == Role.ADMIN) {
            String token = request.getHeader("Authorization").substring(7);
            String currentRole = jwtUtil.extractRole(token);
            if (!"ADMIN".equals(currentRole)) {
                return ResponseEntity.status(403).build();
            }
        }
        
        // Encode password if provided
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(user.getPassword()));
        }
        
        User saved = userRepository.save(user);
        return ResponseEntity.ok(saved);
    }
    
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User existing = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (user.getFullName() != null) existing.setFullName(user.getFullName());
        if (user.getEmail() != null) existing.setEmail(user.getEmail());
        if (user.getPhone() != null) existing.setPhone(user.getPhone());
        if (user.getRole() != null) existing.setRole(user.getRole());
        if (user.getBranch() != null) existing.setBranch(user.getBranch());
        if (user.getZone() != null) existing.setZone(user.getZone());
        if (user.getVehicle() != null) existing.setVehicle(user.getVehicle());
        if (user.getActive() != null) existing.setActive(user.getActive());
        if (user.getCodWalletBalance() != null) existing.setCodWalletBalance(user.getCodWalletBalance());
        
        if (user.getPassword() != null && !user.getPassword().isEmpty() && !user.getPassword().startsWith("$2a$")) {
            existing.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(user.getPassword()));
        }
        
        return ResponseEntity.ok(userRepository.save(existing));
    }
    
    @PatchMapping("/users/{id}/disable")
    public ResponseEntity<User> disableUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        return ResponseEntity.ok(userRepository.save(user));
    }
    
    @GetMapping("/reports/orders")
    public ResponseEntity<List<Order>> getOrdersReport(
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Long riderId,
            @RequestParam(required = false) Long clientId) {
        
        List<Order> orders;
        if (from != null && to != null) {
            orders = orderRepository.findByCreatedAtBetween(from, to);
        } else {
            orders = orderRepository.findAll();
        }
        
        // Apply filters
        if (riderId != null) {
            User rider = userRepository.findById(riderId).orElse(null);
            if (rider != null) {
                orders = orders.stream().filter(o -> o.getRider() != null && o.getRider().getId().equals(riderId)).toList();
            }
        }
        if (clientId != null) {
            orders = orders.stream().filter(o -> o.getClient().getId().equals(clientId)).toList();
        }
        if (branch != null) {
            orders = orders.stream().filter(o -> 
                (o.getRider() != null && branch.equals(o.getRider().getBranch())) ||
                (o.getClient() != null && branch.equals(o.getClient().getBranch()))
            ).toList();
        }
        
        return ResponseEntity.ok(orders);
    }
    
    @GetMapping("/reports/cod")
    public ResponseEntity<List<CodLedger>> getCodReport(
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to,
            @RequestParam(required = false) Long riderId,
            @RequestParam(required = false) Long clientId) {
        
        List<CodLedger> codEntries;
        if (from != null && to != null) {
            if (riderId != null) {
                User rider = userRepository.findById(riderId).orElse(null);
                if (rider != null) {
                    codEntries = codLedgerRepository.findByRiderAndCreatedAtBetween(rider, from, to);
                } else {
                    codEntries = List.of();
                }
            } else if (clientId != null) {
                User client = userRepository.findById(clientId).orElse(null);
                if (client != null) {
                    codEntries = codLedgerRepository.findByClientAndCreatedAtBetween(client, from, to);
                } else {
                    codEntries = List.of();
                }
            } else {
                codEntries = codLedgerRepository.findAll().stream()
                    .filter(c -> c.getCreatedAt().isAfter(from) && c.getCreatedAt().isBefore(to))
                    .toList();
            }
        } else {
            codEntries = codLedgerRepository.findAll();
        }
        
        return ResponseEntity.ok(codEntries);
    }
}


