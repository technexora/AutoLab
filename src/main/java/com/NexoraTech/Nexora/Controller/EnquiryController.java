package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.EnquiryRequest;
import com.NexoraTech.Nexora.DTO.EnquiryUpdateRequest;
import com.NexoraTech.Nexora.Entity.Enquiry;
import com.NexoraTech.Nexora.Service.EnquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enquiries")
@RequiredArgsConstructor
public class EnquiryController {

    private final EnquiryService service;

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority()));
    }

    @GetMapping
    public ResponseEntity<List<Enquiry>> getAll(Authentication auth) {
        if (isAdmin(auth)) {
            return ResponseEntity.ok(service.getAll());
        }
        if (auth != null && auth.getName() != null) {
            return ResponseEntity.ok(service.getByCustomerEmail(auth.getName()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/my")
    public ResponseEntity<List<Enquiry>> getMyEnquiries(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(service.getByCustomerEmail(auth.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enquiry> getById(@PathVariable String id, Authentication auth) {
        Enquiry enquiry = service.getByIdOrCode(id);
        if (!isAdmin(auth) && (auth == null || !enquiry.getCustomerEmail().equalsIgnoreCase(auth.getName()))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(enquiry);
    }

    @PostMapping
    public ResponseEntity<Enquiry> create(@RequestBody EnquiryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Enquiry> update(
            @PathVariable String id,
            @RequestBody EnquiryUpdateRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.ok("Enquiry deleted successfully");
    }
}
