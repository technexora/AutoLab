package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.BookingRequest;
import com.NexoraTech.Nexora.DTO.BookingUpdateRequest;
import com.NexoraTech.Nexora.Entity.Booking;
import com.NexoraTech.Nexora.Service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService service;

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority()));
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAll(Authentication auth) {
        if (isAdmin(auth)) {
            return ResponseEntity.ok(service.getAll());
        }
        if (auth != null && auth.getName() != null) {
            return ResponseEntity.ok(service.getByCustomerEmail(auth.getName()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.getByCustomerEmail(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getById(@PathVariable String id, Authentication auth) {
        Booking booking = service.getByIdOrCode(id);
        if (!isAdmin(auth) && (auth == null || !booking.getCustomerEmail().equalsIgnoreCase(auth.getName()))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(booking);
    }

    @PostMapping
    public ResponseEntity<Booking> create(@RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Booking> update(
            @PathVariable String id,
            @RequestBody BookingUpdateRequest request,
            Authentication auth) {
        boolean admin = isAdmin(auth);
        String callerEmail = auth != null ? auth.getName() : null;
        return ResponseEntity.ok(service.update(id, request, admin, callerEmail));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.ok("Booking deleted successfully");
    }
}
