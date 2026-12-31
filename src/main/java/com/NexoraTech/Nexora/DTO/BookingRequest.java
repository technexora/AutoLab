package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class BookingRequest {
    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String vehicleId;
    private String vehicleName;
    private String bookingType;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private Integer quantity;
    private BigDecimal totalAmount;
    private String deliveryMode;
    private String carModel;
    private String paymentStatus;
    private String notes;
}
