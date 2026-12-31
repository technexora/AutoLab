package com.NexoraTech.Nexora.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Getter
@Setter
@Table(name = "seat")
public class seat extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Section 1: Product Details

    @Column(nullable = false)
    private String seatProductName;

    @Column(nullable = false)
    private String compatibleCarBrand;

    @Column(nullable = false)
    private String compatibleCarModel;

    private String editionFitmentVariant;
    private Integer modelYearSupport;
    private String productionBatchCode;
    private String factoryCadPatternSku;

    // Section 2: Material & Specifications

    private String materialGrade;
    private String seatingLayout;
    private String foamCushionDensity;
    private String warrantyCoverage;
    private String seatCategory;
    private String colorPipingFinish;
    private String stitchingPattern;
    private Integer numberOfSeats;

    private Boolean sideAirbagSafeStitching = false;

    // Section 3: Pricing

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal originalMrp;

    @Column(precision = 12, scale = 2)
    private BigDecimal discount;

    private String moqOrderRule;

    private Boolean bulkWholesaleTierDiscountEligible = false;

    // Section 4: Images

    @Column(columnDefinition = "TEXT")
    private String primarySeatPhoto;

    @OneToMany(mappedBy = "seat", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private List<SeatImage> seatImages = new ArrayList<>();

    // Section 5: Overview

    @Column(columnDefinition = "TEXT")
    private String carSeatDescription;

    @Column(columnDefinition = "TEXT")
    private String highlights;

    private String batchCondition;
    private String stockAvailability;

    private Boolean featured = false;
    private Boolean published = true;

    // Analytics
    private Long views = 0L;

    // SKU & QR Code

    @Column(unique = true)
    private String seatSku;

    private String qrCodeImage;

    @OneToOne(mappedBy = "seat", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnore
    private QrCodeRecord qrCodeRecord;

    // Soft Delete

    private Boolean deleted = false;

    // ---- Helper methods to keep image lists compatible with existing code & frontend JSON ----

    @JsonProperty("galleryImages")
    public List<String> getGalleryImages() {
        return getImagesByType("GALLERY");
    }

    @JsonProperty("installedImages")
    public List<String> getInstalledImages() {
        return getImagesByType("INSTALLED");
    }

    @JsonProperty("stitchingImages")
    public List<String> getStitchingImages() {
        return getImagesByType("STITCHING");
    }

    private List<String> getImagesByType(String type) {
        if (seatImages == null) {
            return List.of();
        }
        return seatImages.stream()
                .filter(img -> type.equalsIgnoreCase(img.getImageType()))
                .map(SeatImage::getImageUrl)
                .toList();
    }

    public void addGalleryImage(String url) {
        if (url != null && !url.isBlank()) {
            seatImages.add(new SeatImage(this, "GALLERY", url));
        }
    }

    public void addInstalledImage(String url) {
        if (url != null && !url.isBlank()) {
            seatImages.add(new SeatImage(this, "INSTALLED", url));
        }
    }

    public void addStitchingImage(String url) {
        if (url != null && !url.isBlank()) {
            seatImages.add(new SeatImage(this, "STITCHING", url));
        }
    }

    @JsonProperty("qrCode")
    public Map<String, Object> getQrCode() {
        Map<String, Object> map = new LinkedHashMap<>();
        if (qrCodeRecord != null) {
            map.put("qrId", qrCodeRecord.getQrId());
            map.put("generatedAt", qrCodeRecord.getGeneratedAt() != null
                    ? qrCodeRecord.getGeneratedAt()
                    : qrCodeRecord.getCreatedAt());
            map.put("status", qrCodeRecord.getStatus());
            map.put("scanCount", qrCodeRecord.getScanCount() != null ? qrCodeRecord.getScanCount() : 0L);
            map.put("payload", qrCodeRecord.getPayload());
            return map;
        }
        map.put("qrId", this.id != null ? "QR-" + this.id : null);
        map.put("generatedAt", this.getCreatedAt());
        map.put("status", Boolean.TRUE.equals(this.published) ? "Active" : "Inactive");
        map.put("scanCount", 0L);
        return map;
    }
}
