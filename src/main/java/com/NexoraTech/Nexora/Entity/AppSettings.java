package com.NexoraTech.Nexora.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "app_settings")
@Getter
@Setter
public class AppSettings extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String tagline;
    private String websiteUrl;
    private String email;
    private String phone;

    @Column(columnDefinition = "TEXT")
    private String address;

    private String workingHours;
    private String currency = "INR";

    @Column(columnDefinition = "TEXT")
    private String logoUrl;

    private Boolean notifyNewEnquiry = true;
    private Boolean notifyNewBooking = true;
    private Boolean notifyQrScans = true;
    private Boolean twoFactorRequired = true;
    private Integer sessionTimeoutMinutes = 60;
}
