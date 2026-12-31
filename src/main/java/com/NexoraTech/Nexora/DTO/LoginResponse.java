package com.NexoraTech.Nexora.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long id;
    private String fullName;
    private String email;
    private String role;
    private String status;

    public LoginResponse(String token, String email, String role) {
        this.token = token;
        this.tokenType = "Bearer";
        this.email = email;
        this.role = role;
    }

    public LoginResponse(String token, Long id, String fullName, String email, String role, String status) {
        this.token = token;
        this.tokenType = "Bearer";
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.status = status;
    }
}
