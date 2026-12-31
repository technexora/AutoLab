package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.CarBrandRequest;
import com.NexoraTech.Nexora.Entity.CarBrand;
import com.NexoraTech.Nexora.Service.CarBrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/car-brands")
@RequiredArgsConstructor
public class CarBrandController {

    private final CarBrandService carBrandService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CarBrand> createBrand(
            @ModelAttribute CarBrandRequest request,
            @RequestParam(value = "logo", required = false) MultipartFile logo
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carBrandService.createBrand(request, logo));
    }

    @GetMapping
    public ResponseEntity<List<CarBrand>> getAllBrands() {
        return ResponseEntity.ok(carBrandService.getAllBrands());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarBrand> getBrandById(@PathVariable Long id) {
        return ResponseEntity.ok(carBrandService.getBrandById(id));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CarBrand> updateBrand(
            @PathVariable Long id,
            @ModelAttribute CarBrandRequest request,
            @RequestParam(value = "logo", required = false) MultipartFile logo
    ) {
        return ResponseEntity.ok(carBrandService.updateBrand(id, request, logo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBrand(@PathVariable Long id) {
        carBrandService.deleteBrand(id);
        return ResponseEntity.ok("Car brand deleted successfully");
    }
}
