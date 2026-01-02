package com.quickbox.controller;

import com.quickbox.model.Order;
import com.quickbox.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/track")
@CrossOrigin(origins = "*")
public class PackageController {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @GetMapping("/{trackingCode}")
    public ResponseEntity<Map<String, Object>> trackPackage(@PathVariable String trackingCode) {
        Optional<Order> orderOpt = orderRepository.findByTrackingCode(trackingCode);
        Map<String, Object> response = new HashMap<>();
        
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            Map<String, Object> orderData = new HashMap<>();
            orderData.put("trackingCode", order.getTrackingCode());
            orderData.put("status", order.getStatus().name());
            orderData.put("pickupAddress", order.getPickupAddress());
            orderData.put("deliveryAddress", order.getDeliveryAddress());
            orderData.put("receiverName", order.getReceiverName());
            orderData.put("receiverPhone", order.getReceiverPhone());
            orderData.put("createdAt", order.getCreatedAt());
            orderData.put("pickedUpAt", order.getPickedUpAt());
            orderData.put("deliveredAt", order.getDeliveredAt());
            orderData.put("estimatedDelivery", order.getEstimatedDelivery());
            
            response.put("success", true);
            response.put("data", orderData);
        } else {
            response.put("success", false);
            response.put("message", "Package not found with tracking code: " + trackingCode);
        }
        
        return ResponseEntity.ok(response);
    }
}


