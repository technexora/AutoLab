package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.Entity.RecentView;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.RecentViewRepository;
import com.NexoraTech.Nexora.Service.seatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/recent-views")
@RequiredArgsConstructor
@Transactional
public class RecentViewController {

    private final RecentViewRepository repository;
    private final seatService seatService;

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<RecentView>> getRecentViews(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(
                repository.findTop6ByUserEmailIgnoreCaseOrderByViewedAtDesc(auth.getName())
        );
    }

    @PostMapping("/{seatId}")
    public ResponseEntity<RecentView> recordView(
            @PathVariable String seatId,
            Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        seat s = seatService.getSeatByIdOrSku(seatId);
        RecentView view = repository.findByUserEmailIgnoreCaseAndSeatId(auth.getName(), s.getId())
                .orElseGet(() -> {
                    RecentView fresh = new RecentView();
                    fresh.setUserEmail(auth.getName());
                    fresh.setSeat(s);
                    return fresh;
                });
        view.setViewedAt(LocalDateTime.now());
        return ResponseEntity.ok(repository.save(view));
    }
}
