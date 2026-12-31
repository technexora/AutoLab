package com.NexoraTech.Nexora.DTO;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String role,
        String status,
        String companyTitle,
        String address,
        String photoUrl,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt,
        String createdBy,
        String modifiedBy
) {
}
