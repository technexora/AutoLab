
package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SeatRequest {

    private String seatProductName;
    private String compatibleCarBrand;
    private String compatibleCarModel;

    private String editionFitmentVariant;
    private Integer modelYearSupport;
    private String productionBatchCode;
    private String factoryCadPatternSku;

    private String materialGrade;
    private String seatingLayout;
    private String foamCushionDensity;
    private String warrantyCoverage;
    private String seatCategory;
    private String colorPipingFinish;
    private String stitchingPattern;
    private Integer numberOfSeats;

    private Boolean sideAirbagSafeStitching;

    private BigDecimal sellingPrice;
    private BigDecimal originalMrp;
    private BigDecimal discount;

    private String moqOrderRule;
    private Boolean bulkWholesaleTierDiscountEligible;

    private String carSeatDescription;
    private String highlights;
    private String batchCondition;
    private String stockAvailability;

    private Boolean featured;
    private Boolean published;
}
