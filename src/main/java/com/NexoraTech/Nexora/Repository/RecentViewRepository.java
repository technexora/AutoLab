package com.NexoraTech.Nexora.Repository;

import com.NexoraTech.Nexora.Entity.RecentView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecentViewRepository extends JpaRepository<RecentView, Long> {

    List<RecentView> findTop6ByUserEmailIgnoreCaseOrderByViewedAtDesc(String userEmail);

    Optional<RecentView> findByUserEmailIgnoreCaseAndSeatId(String userEmail, Long seatId);
}
