package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.Enquiry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    List<Enquiry> findByDeletedFalseOrderByCreatedAtDesc();

    List<Enquiry> findByCustomerEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(String customerEmail);

    List<Enquiry> findByCustomerIdAndDeletedFalseOrderByCreatedAtDesc(String customerId);

    Optional<Enquiry> findByIdAndDeletedFalse(Long id);

    Optional<Enquiry> findByEnquiryCodeIgnoreCaseAndDeletedFalse(String enquiryCode);

    long countByDeletedFalse();

    long countByStatusIgnoreCaseAndDeletedFalse(String status);
}
