package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettingsRequest {
    private String companyName;
    private String tagline;
    private String websiteUrl;
    private String email;
    private String phone;
    private String address;
    private String workingHours;
    private String currency;
    private Boolean notifyNewEnquiry;
    private Boolean notifyNewBooking;
    private Boolean notifyQrScans;
    private Boolean twoFactorRequired;
    private Integer sessionTimeoutMinutes;
}
