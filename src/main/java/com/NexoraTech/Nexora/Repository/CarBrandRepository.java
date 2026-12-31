package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.CarBrand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarBrandRepository extends JpaRepository<CarBrand, Long> {

    List<CarBrand> findByDeletedFalse();

    List<CarBrand> findByDeletedFalseOrderByCreatedAtDesc();

    Optional<CarBrand> findByIdAndDeletedFalse(Long id);

    boolean existsByBrandNameIgnoreCaseAndDeletedFalse(String brandName);

    boolean existsByBrandNameIgnoreCaseAndDeletedFalseAndIdNot(String brandName, Long id);
}
