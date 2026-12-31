package com.NexoraTech.Nexora.DTO;

import java.time.LocalDateTime;

public record QrResponse(
        Long id,
        String qrId,
        Long seatId,
        String seatSku,
        String seatName,
        String payload,
        String qrImagePath,
        String status,
        Long scanCount,
        LocalDateTime generatedAt,
        LocalDateTime lastScannedAt,
        LocalDateTime createdAt,
        LocalDateTime modifiedAt,
        String createdBy,
        String modifiedBy
) {
}
