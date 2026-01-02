package com.quickbox.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class QuoteRequestDTO {
    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100)
    private String email;
    
    @NotBlank(message = "Contact number is required")
    @Size(max = 20)
    private String contactNumber;
    
    @Size(max = 50)
    private String serviceType;
    
    @Size(max = 200)
    private String pickupLocation;
    
    @Size(max = 200)
    private String deliveryDestination;
    
    @Size(max = 50)
    private String packageWeight;
    
    @Size(max = 50)
    private String height;
    
    @Size(max = 50)
    private String width;
    
    @Size(max = 50)
    private String length;
    
    @Size(max = 100)
    private String additionalServices;
    
    // Getters and Setters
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
}



