package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarBrandRequest {

    private String brandName;
    private String origin;
    private String supportedModels;
    private String seatDesigns;
    private Boolean featured;
    private Boolean active;
}
