package com.quickbox.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "packages")
public class Package {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Tracking ID is required")
    @Size(max = 50)
    @Column(name = "tracking_id", nullable = false, unique = true)
    private String trackingId;
    
    @NotBlank(message = "Recipient name is required")
    @Size(max = 100)
    @Column(name = "recipient_name", nullable = false)
    private String recipientName;
    
    @Size(max = 100)
    @Column(name = "sender_name")
    private String senderName;
    
    @Size(max = 200)
    @Column(name = "pickup_address")
    private String pickupAddress;
    
    @Size(max = 200)
    @Column(name = "delivery_address")
    private String deliveryAddress;
    
    @Size(max = 50)
    @Column(name = "package_weight")
    private String packageWeight;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private PackageStatus status = PackageStatus.PENDING;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @PrePersist
    protected void onCreate() {
        if (trackingId == null || trackingId.isEmpty()) {
            trackingId = generateTrackingId();
        }
        createdAt = LocalDateTime.now();
    }
    
    private String generateTrackingId() {
        return "QB" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }
    
    public enum PackageStatus {
        PENDING, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, RETURNED
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTrackingId() {
        return trackingId;
    }
    
    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }
    
    public String getRecipientName() {
        return recipientName;
    }
    
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getPickupAddress() {
        return pickupAddress;
    }
    
    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }
    
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
    
    public String getPackageWeight() {
        return packageWeight;
    }
    
    public void setPackageWeight(String packageWeight) {
        this.packageWeight = packageWeight;
    }
    
    public PackageStatus getStatus() {
        return status;
    }
    
    public void setStatus(PackageStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getEstimatedDelivery() {
        return estimatedDelivery;
    }
    
    public void setEstimatedDelivery(LocalDateTime estimatedDelivery) {
        this.estimatedDelivery = estimatedDelivery;
    }
    
    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}



