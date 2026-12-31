package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.QrResponse;
import com.NexoraTech.Nexora.Service.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @GetMapping
    public ResponseEntity<List<QrResponse>> getAll() {
        return ResponseEntity.ok(qrCodeService.getAll());
    }

    @GetMapping("/{seatId}")
    public ResponseEntity<QrResponse> getBySeatId(@PathVariable String seatId) {
        return ResponseEntity.ok(qrCodeService.getBySeatId(seatId));
    }

    @PostMapping("/generate/{seatId}")
    public ResponseEntity<QrResponse> generateForSeat(@PathVariable String seatId) {
        return ResponseEntity.ok(qrCodeService.generateOrRegenerate(seatId));
    }

    @PostMapping("/scan/{qrOrSeatId}")
    public ResponseEntity<QrResponse> recordScan(@PathVariable String qrOrSeatId) {
        return ResponseEntity.ok(qrCodeService.recordScan(qrOrSeatId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<QrResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String status = body != null ? body.get("status") : null;
        return ResponseEntity.ok(qrCodeService.updateStatus(id, status));
    }
}
