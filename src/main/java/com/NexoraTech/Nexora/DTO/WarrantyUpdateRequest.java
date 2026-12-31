package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WarrantyUpdateRequest {
    private String status;
    private LocalDate expiryDate;
    private String adminRemarks;
}
