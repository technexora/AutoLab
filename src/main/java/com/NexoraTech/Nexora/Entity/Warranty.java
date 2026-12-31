package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "warranties")
@Getter
@Setter
public class Warranty extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warranty_code", unique = true, nullable = false, length = 60)
    private String warrantyCode;

    // Link to Product (Seat)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id")
    @JsonIgnore
    private seat seat;

    // Product Snapshot Details (preserved even if product is later edited)
    private Long productId;
    private String productSku;

    @Column(nullable = false)
    private String productName;

    private String productBrand;
    private String productModel;
    private String productCategory;
    private String productMaterial;
    private String productColor;
    private String stitchingPattern;

    @Column(precision = 12, scale = 2)
    private BigDecimal productPrice;

    private String warrantyCoverage;
    private String qrId;

    @Column(columnDefinition = "TEXT")
    private String primaryProductImage;

    // Customer / User Details
    @Column(nullable = false)
    private String userName;

    @Column(nullable = false, length = 30)
    private String mobileNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 20)
    private String aadhaarNumber;

    // Vehicle & Purchase Details
    private String carModel;
    private String carRegistrationNo;
    private LocalDate purchaseDate;
    private LocalDate expiryDate;
    private String invoiceNumber;
    private String dealerName;

    @Column(length = 1000)
    private String cityAddress;

    // Warranty Status & Remarks
    @Column(nullable = false, length = 40)
    private String status = "Active"; // Active, Pending Verification, Expired, Claimed, Rejected

    @Column(columnDefinition = "TEXT")
    private String adminRemarks;

    private Boolean deleted = false;

    @JsonProperty("maskedAadhaar")
    public String getMaskedAadhaar() {
        if (aadhaarNumber == null || aadhaarNumber.length() < 4) {
            return "XXXX-XXXX-XXXX";
        }
        String digits = aadhaarNumber.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "XXXX-XXXX-XXXX";
        }
        return "XXXX-XXXX-" + digits.substring(digits.length() - 4);
    }
}
