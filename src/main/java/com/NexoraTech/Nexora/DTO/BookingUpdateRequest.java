package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class BookingUpdateRequest {
    private String status;
    private String paymentStatus;
    private LocalDate appointmentDate;
    private String appointmentTime;
    private String notes;
}
