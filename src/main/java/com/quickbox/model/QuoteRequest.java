package com.quickbox.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "quote_requests")
public class QuoteRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Size(max = 100)
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100)
    @Column(nullable = false)
    private String email;
    
    @NotBlank(message = "Contact number is required")
    @Size(max = 20)
    @Column(name = "contact_number", nullable = false)
    private String contactNumber;
    
    @Size(max = 50)
    @Column(name = "service_type")
    private String serviceType;
    
    @Size(max = 200)
    @Column(name = "pickup_location")
    private String pickupLocation;
    
    @Size(max = 200)
    @Column(name = "delivery_destination")
    private String deliveryDestination;
    
    @Size(max = 50)
    @Column(name = "package_weight")
    private String packageWeight;
    
    @Size(max = 50)
    private String height;
    
    @Size(max = 50)
    private String width;
    
    @Size(max = 50)
    private String length;
    
    @Size(max = 100)
    @Column(name = "additional_services")
    private String additionalServices;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private QuoteStatus status = QuoteStatus.PENDING;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    public enum QuoteStatus {
        PENDING, PROCESSING, QUOTED, ACCEPTED, REJECTED
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getContactNumber() {
        return contactNumber;
    }
    
    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
    
    public String getServiceType() {
        return serviceType;
    }
    
    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }
    
    public String getPickupLocation() {
        return pickupLocation;
    }
    
    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }
    
    public String getDeliveryDestination() {
        return deliveryDestination;
    }
    
    public void setDeliveryDestination(String deliveryDestination) {
        this.deliveryDestination = deliveryDestination;
    }
    
    public String getPackageWeight() {
        return packageWeight;
    }
    
    public void setPackageWeight(String packageWeight) {
        this.packageWeight = packageWeight;
    }
    
    public String getHeight() {
        return height;
    }
    
    public void setHeight(String height) {
        this.height = height;
    }
    
    public String getWidth() {
        return width;
    }
    
    public void setWidth(String width) {
        this.width = width;
    }
    
    public String getLength() {
        return length;
    }
    
    public void setLength(String length) {
        this.length = length;
    }
    
    public String getAdditionalServices() {
        return additionalServices;
    }
    
    public void setAdditionalServices(String additionalServices) {
        this.additionalServices = additionalServices;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public QuoteStatus getStatus() {
        return status;
    }
    
    public void setStatus(QuoteStatus status) {
        this.status = status;
    }
}



