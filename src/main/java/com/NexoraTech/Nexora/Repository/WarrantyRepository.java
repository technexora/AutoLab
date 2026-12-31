package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.Warranty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WarrantyRepository extends JpaRepository<Warranty, Long> {

    List<Warranty> findByDeletedFalseOrderByCreatedAtDesc();

    List<Warranty> findByEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(String email);

    List<Warranty> findByProductIdAndDeletedFalseOrderByCreatedAtDesc(Long productId);

    Optional<Warranty> findByIdAndDeletedFalse(Long id);

    Optional<Warranty> findByWarrantyCodeIgnoreCaseAndDeletedFalse(String warrantyCode);

    long countByDeletedFalse();
}
