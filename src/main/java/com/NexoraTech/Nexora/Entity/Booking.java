package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", unique = true, nullable = false, length = 50)
    private String bookingCode;

    private String customerId;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private String customerPhone;

    private String vehicleId;

    private String vehicleName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    @JsonIgnore
    private seat seat;

    private String bookingType;

    private LocalDate bookingDate;

    private LocalDate appointmentDate;

    private String appointmentTime;

    private Integer quantity = 1;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount;

    private String deliveryMode;

    private String carModel;

    @Column(nullable = false, length = 40)
    private String status = "Pending"; // Pending, Approved, Completed, Rejected, Cancelled

    @Column(length = 120)
    private String paymentStatus = "Pending Confirmation";

    @Column(columnDefinition = "TEXT")
    private String notes;

    private Boolean deleted = false;
}
