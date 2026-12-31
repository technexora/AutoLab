package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByDeletedFalseOrderByCreatedAtDesc();

    List<Booking> findByCustomerEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(String customerEmail);

    List<Booking> findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(String customerId);

    Optional<Booking> findByIdAndDeletedFalse(Long id);

    Optional<Booking> findByBookingCodeIgnoreCaseAndDeletedFalse(String bookingCode);

    long countByDeletedFalse();

    long countByStatusIgnoreCaseAndDeletedFalse(String status);
}
