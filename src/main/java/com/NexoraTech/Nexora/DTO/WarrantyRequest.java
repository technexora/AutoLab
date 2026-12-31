package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class WarrantyRequest {
    private String seatId; // numeric ID or SKU
    private String qrId;
    private String userName;
    private String mobileNumber;
    private String email;
    private String aadhaarNumber;
    private String carModel;
    private String carRegistrationNo;
    private LocalDate purchaseDate;
    private String invoiceNumber;
    private String dealerName;
    private String cityAddress;
}
