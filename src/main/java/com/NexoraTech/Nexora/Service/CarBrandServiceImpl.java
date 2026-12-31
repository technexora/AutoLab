package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.CarBrandRequest;
import com.NexoraTech.Nexora.Entity.CarBrand;
import com.NexoraTech.Nexora.Repository.CarBrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CarBrandServiceImpl implements CarBrandService {

    private final CarBrandRepository repository;
    private final FileStorageService fileStorageService;

    private static final String UPLOAD_DIR = "car-brands";

    @Override
    public CarBrand createBrand(CarBrandRequest request, MultipartFile logo) {
        if (request.getBrandName() == null || request.getBrandName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand name is required");
        }

        String trimmedName = request.getBrandName().trim();
        if (repository.existsByBrandNameIgnoreCaseAndDeletedFalse(trimmedName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Car brand already exists");
        }

        CarBrand brand = new CarBrand();
        brand.setBrandName(trimmedName);
        brand.setOrigin(request.getOrigin() != null ? request.getOrigin().trim() : "India");
        brand.setSupportedModels(request.getSupportedModels());
        brand.setSeatDesigns(request.getSeatDesigns() != null && !request.getSeatDesigns().isBlank()
                ? request.getSeatDesigns().trim()
                : "Auto");
        brand.setFeatured(request.getFeatured() != null ? request.getFeatured() : false);
        brand.setActive(request.getActive() != null ? request.getActive() : true);
        brand.setDeleted(false);

        if (logo != null && !logo.isEmpty()) {
            brand.setBrandLogo(fileStorageService.storeImage(logo, UPLOAD_DIR));
        }

        return repository.save(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarBrand> getAllBrands() {
        return repository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public CarBrand getBrandById(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Car brand not found with ID: " + id
                ));
    }

    @Override
    public CarBrand updateBrand(Long id, CarBrandRequest request, MultipartFile logo) {
        CarBrand brand = getBrandById(id);

        if (request.getBrandName() != null && !request.getBrandName().isBlank()) {
            String trimmedName = request.getBrandName().trim();
            if (repository.existsByBrandNameIgnoreCaseAndDeletedFalseAndIdNot(trimmedName, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Another car brand with this name already exists");
            }
            brand.setBrandName(trimmedName);
        }

        if (request.getOrigin() != null) {
            brand.setOrigin(request.getOrigin());
        }

        if (request.getSupportedModels() != null) {
            brand.setSupportedModels(request.getSupportedModels());
        }

        if (request.getSeatDesigns() != null) {
            brand.setSeatDesigns(request.getSeatDesigns());
        }

        if (request.getFeatured() != null) {
            brand.setFeatured(request.getFeatured());
        }

        if (request.getActive() != null) {
            brand.setActive(request.getActive());
        }

        if (logo != null && !logo.isEmpty()) {
            brand.setBrandLogo(fileStorageService.storeImage(logo, UPLOAD_DIR));
        }

        return repository.save(brand);
    }

    @Override
    public void deleteBrand(Long id) {
        CarBrand brand = getBrandById(id);
        brand.setDeleted(true);
        repository.save(brand);
    }
}
