package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.QrCodeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QrCodeRepository extends JpaRepository<QrCodeRecord, Long> {

    List<QrCodeRecord> findByDeletedFalseOrderByCreatedAtDesc();

    Optional<QrCodeRecord> findBySeatIdAndDeletedFalse(Long seatId);

    Optional<QrCodeRecord> findByQrIdIgnoreCaseAndDeletedFalse(String qrId);

    Optional<QrCodeRecord> findByIdAndDeletedFalse(Long id);
}
