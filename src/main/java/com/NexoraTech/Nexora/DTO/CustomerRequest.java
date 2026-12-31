package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerRequest {
    private String name;
    private String email;
    private String phone;
    private String address;
    private String status;
    private String preferredBrand;
    private String notes;
}
