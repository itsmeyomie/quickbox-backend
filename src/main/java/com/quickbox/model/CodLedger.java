package com.quickbox.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "cod_ledger")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne
    @JoinColumn(name = "rider_id")
    private User rider;
    
    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;
    
    @Column(name = "amount", columnDefinition = "DECIMAL(10,2)", nullable = false)
    private Double amount;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CodStatus status = CodStatus.COLLECTED;
    
    private String paymentMethod; // CASH, MPESA, etc.
    
    private String mpesaCode;
    
    private LocalDateTime collectedAt;
    
    private LocalDateTime remittedAt;
    
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (collectedAt == null) {
            collectedAt = LocalDateTime.now();
        }
    }
}


