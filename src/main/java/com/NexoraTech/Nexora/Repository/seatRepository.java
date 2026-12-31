package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface seatRepository extends JpaRepository<seat, Long> {

    List<seat> findByDeletedFalse();

    List<seat> findByDeletedFalseOrderByCreatedAtDesc();

    Optional<seat> findByIdAndDeletedFalse(Long id);

    Optional<seat> findBySeatSkuIgnoreCaseAndDeletedFalse(String seatSku);

    long countByDeletedFalse();

    long countByStockAvailabilityIgnoreCaseAndDeletedFalse(String stockAvailability);
}
