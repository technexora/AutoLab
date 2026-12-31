package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.SeatCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatCategoryRepository extends JpaRepository<SeatCategory, Long> {

    List<SeatCategory> findByDeletedFalseOrderByCreatedAtDesc();

    Optional<SeatCategory> findByIdAndDeletedFalse(Long id);

    boolean existsByNameIgnoreCaseAndDeletedFalse(String name);

    boolean existsBySlugIgnoreCaseAndDeletedFalse(String slug);

    boolean existsByNameIgnoreCaseAndDeletedFalseAndIdNot(String name, Long id);
}
