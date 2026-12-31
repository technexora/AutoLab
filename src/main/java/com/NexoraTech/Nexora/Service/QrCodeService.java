package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.QrResponse;
import com.NexoraTech.Nexora.Entity.QrCodeRecord;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.QrCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final seatService seatService;
    private final Random random = new Random();

    private String buildPayload(seat s) {
        return "http://localhost:5173/warranty/scan/" + s.getId();
    }

    private QrResponse toResponse(QrCodeRecord record) {
        seat s = record.getSeat();
        return new QrResponse(
                record.getId(),
                record.getQrId(),
                s != null ? s.getId() : null,
                s != null ? s.getSeatSku() : null,
                s != null ? s.getSeatProductName() : null,
                record.getPayload(),
                record.getQrImagePath(),
                record.getStatus(),
                record.getScanCount(),
                record.getGeneratedAt(),
                record.getLastScannedAt(),
                record.getCreatedAt(),
                record.getModifiedAt(),
                record.getCreatedBy(),
                record.getModifiedBy()
        );
    }

    private QrCodeRecord ensureQrExists(seat s) {
        return qrCodeRepository.findBySeatIdAndDeletedFalse(s.getId())
                .orElseGet(() -> {
                    QrCodeRecord fresh = new QrCodeRecord();
                    fresh.setQrId("QR-NXS-" + s.getId() + "-" + (10 + random.nextInt(90)));
                    fresh.setSeat(s);
                    fresh.setPayload(buildPayload(s));
                    fresh.setStatus(Boolean.TRUE.equals(s.getPublished()) ? "Active" : "Inactive");
                    fresh.setScanCount(0L);
                    fresh.setGeneratedAt(LocalDateTime.now());
                    fresh.setDeleted(false);
                    return qrCodeRepository.save(fresh);
                });
    }

    @Transactional(readOnly = true)
    public List<QrResponse> getAll() {
        return qrCodeRepository.findByDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public QrResponse getBySeatId(String seatIdOrSku) {
        seat s = seatService.getSeatByIdOrSku(seatIdOrSku);
        QrCodeRecord record = ensureQrExists(s);
        return toResponse(record);
    }

    public QrResponse generateOrRegenerate(String seatIdOrSku) {
        seat s = seatService.getSeatByIdOrSku(seatIdOrSku);
        QrCodeRecord record = qrCodeRepository.findBySeatIdAndDeletedFalse(s.getId())
                .orElseGet(() -> {
                    QrCodeRecord fresh = new QrCodeRecord();
                    fresh.setSeat(s);
                    fresh.setScanCount(0L);
                    fresh.setDeleted(false);
                    return fresh;
                });

        String qrId = "QR-NXS-" + s.getId() + "-" + (10 + random.nextInt(90));
        record.setQrId(qrId);
        record.setPayload(buildPayload(s));
        record.setStatus("Active");
        record.setGeneratedAt(LocalDateTime.now());
        record.setDeleted(false);

        return toResponse(qrCodeRepository.save(record));
    }

    public QrResponse recordScan(String qrOrSeatId) {
        QrCodeRecord record = qrCodeRepository.findByQrIdIgnoreCaseAndDeletedFalse(qrOrSeatId)
                .orElseGet(() -> {
                    seat s = seatService.getSeatByIdOrSku(qrOrSeatId);
                    return ensureQrExists(s);
                });

        long scans = record.getScanCount() != null ? record.getScanCount() : 0L;
        record.setScanCount(scans + 1L);
        record.setLastScannedAt(LocalDateTime.now());
        return toResponse(qrCodeRepository.save(record));
    }

    public QrResponse updateStatus(Long id, String status) {
        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        QrCodeRecord record = qrCodeRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "QR record not found with ID: " + id
                ));
        record.setStatus(status.trim());
        return toResponse(qrCodeRepository.save(record));
    }
}
