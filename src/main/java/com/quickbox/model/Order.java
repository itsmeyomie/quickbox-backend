package com.quickbox.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String trackingCode;
    
    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;
    
    @ManyToOne
    @JoinColumn(name = "rider_id")
    private User rider;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CREATED;
    
    private String pickupAddress;
    
    private String deliveryAddress;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String packageDescription;
    
    private Double packageWeight;
    
    @Column(name = "cod_amount", columnDefinition = "DECIMAL(10,2) DEFAULT 0.00")
    private Double codAmount = 0.0;
    
    private Boolean codCollected = false;
    
    private String podFilePath;
    
    private String podReceiverName;
    
    private String podReceiverPhone;
    
    private String podNotes;
    
    private String failureReason;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime assignedAt;
    
    private LocalDateTime pickedUpAt;
    
    private LocalDateTime deliveredAt;
    
    private LocalDateTime estimatedDelivery;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (trackingCode == null) {
            trackingCode = generateTrackingCode();
        }
    }
    
    private String generateTrackingCode() {
        return "QB" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
}


