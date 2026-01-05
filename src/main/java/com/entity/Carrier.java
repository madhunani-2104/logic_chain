package com.logichain.entity;

import lombok.*;
import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carriers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Carrier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    private String contactPerson;
    private String email;
    private String phone;
    private String address;

    @Enumerated(EnumType.STRING)
    private CarrierType type;

    private String serviceType;

    @Column(precision = 10, scale = 2)
    private BigDecimal baseRate;

    @Column(precision = 10, scale = 2)
    private BigDecimal perKgRate;

    @Column(precision = 10, scale = 2)
    private BigDecimal perKmRate;

    @Enumerated(EnumType.STRING)
    private CarrierStatus status = CarrierStatus.ACTIVE;

    @OneToMany(mappedBy = "carrier", fetch = FetchType.LAZY)
    private List<Shipment> shipments = new ArrayList<>();

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;

    public enum CarrierType {
        AIR, ROAD, SEA, RAIL, COURIER
    }

    public enum CarrierStatus {
        ACTIVE, INACTIVE, SUSPENDED
    }

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
        updatedAt = java.time.LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = java.time.LocalDateTime.now();
    }
}