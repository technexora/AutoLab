package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.WarrantyRequest;
import com.NexoraTech.Nexora.DTO.WarrantyUpdateRequest;
import com.NexoraTech.Nexora.Entity.Warranty;
import com.NexoraTech.Nexora.Service.WarrantyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warranties")
@RequiredArgsConstructor
public class WarrantyController {

    private final WarrantyService warrantyService;

    @PostMapping
    public ResponseEntity<Warranty> registerWarranty(@RequestBody WarrantyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(warrantyService.registerWarranty(request));
    }

    @GetMapping
    public ResponseEntity<List<Warranty>> getAll() {
        return ResponseEntity.ok(warrantyService.getAll());
    }

    @GetMapping("/my")
    public ResponseEntity<List<Warranty>> getMyWarranties(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(warrantyService.getByEmail(auth.getName()));
    }

    @GetMapping("/{idOrCode}")
    public ResponseEntity<Warranty> getByIdOrCode(@PathVariable String idOrCode) {
        return ResponseEntity.ok(warrantyService.getByIdOrCode(idOrCode));
    }

    @PutMapping("/{idOrCode}")
    public ResponseEntity<Warranty> update(
            @PathVariable String idOrCode,
            @RequestBody WarrantyUpdateRequest request) {
        return ResponseEntity.ok(warrantyService.update(idOrCode, request));
    }

    @DeleteMapping("/{idOrCode}")
    public ResponseEntity<String> delete(@PathVariable String idOrCode) {
        warrantyService.delete(idOrCode);
        return ResponseEntity.ok("Warranty record deleted successfully");
    }
}
