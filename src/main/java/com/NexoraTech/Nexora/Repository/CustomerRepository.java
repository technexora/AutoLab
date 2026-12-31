package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByDeletedFalseOrderByCreatedAtDesc();

    Optional<Customer> findByIdAndDeletedFalse(Long id);

    Optional<Customer> findByCustomerCodeIgnoreCaseAndDeletedFalse(String customerCode);

    Optional<Customer> findByEmailIgnoreCaseAndDeletedFalse(String email);

    boolean existsByEmailIgnoreCaseAndDeletedFalse(String email);

    long countByDeletedFalse();
}
