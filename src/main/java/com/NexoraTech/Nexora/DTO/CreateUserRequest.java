package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {

    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String status;
    private String companyTitle;
    private String address;
    private String password;
}

