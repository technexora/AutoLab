package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EnquiryRequest {
    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String vehicleId;
    private String vehicleName;
    private String subject;
    private String message;
}
