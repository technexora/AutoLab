
package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRoleIgnoreCase(String role);
}
