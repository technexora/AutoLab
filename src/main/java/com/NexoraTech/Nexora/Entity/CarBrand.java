package com.NexoraTech.Nexora.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "car_brands")
@Getter
@Setter
public class CarBrand extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String brandName;

    private String origin;

    @Column(columnDefinition = "TEXT")
    private String supportedModels;

    @Column(columnDefinition = "TEXT")
    private String seatDesigns;

    private String brandLogo;

    private Boolean featured = false;

    private Boolean active = true;

    private Boolean deleted = false;
}
