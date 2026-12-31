package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.Entity.QrCodeRecord;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.QrCodeRepository;
import com.NexoraTech.Nexora.Repository.seatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class seatServiceImpl implements seatService {

    private final seatRepository seatRepository;
    private final QrCodeRepository qrCodeRepository;
    private final FileStorageService fileStorageService;

    private static final String UPLOAD_DIR = "seats";
    private final Random random = new Random();

    private String uploadSeatImage(Long seatId, MultipartFile file) {
        return fileStorageService.storeImage(file, UPLOAD_DIR + "/" + seatId);
    }

    private QrCodeRecord createInitialQrForSeat(seat savedSeat) {
        QrCodeRecord qr = new QrCodeRecord();
        String qrId = "QR-NXS-" + savedSeat.getId() + "-" + (10 + random.nextInt(90));
        qr.setQrId(qrId);
        qr.setSeat(savedSeat);
        qr.setPayload("http://localhost:5173/warranty/scan/" + savedSeat.getId());
        qr.setStatus(Boolean.TRUE.equals(savedSeat.getPublished()) ? "Active" : "Inactive");
        qr.setScanCount(0L);
        qr.setGeneratedAt(LocalDateTime.now());
        qr.setDeleted(false);
        return qrCodeRepository.save(qr);
    }

    @Override
    public seat createSeat(
            seat seatData,
            MultipartFile primaryImage,
            List<MultipartFile> galleryImages,
            List<MultipartFile> installedImages,
            List<MultipartFile> stitchingImages) {

        if (seatData.getSeatProductName() == null || seatData.getSeatProductName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seat product name is required");
        }
        if (seatData.getCompatibleCarBrand() == null || seatData.getCompatibleCarBrand().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compatible car brand is required");
        }
        if (seatData.getCompatibleCarModel() == null || seatData.getCompatibleCarModel().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Compatible car model is required");
        }
        if (seatData.getSellingPrice() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selling price is required");
        }

        seatData.setId(null);
        seatData.setDeleted(false);
        if (seatData.getViews() == null) {
            seatData.setViews(0L);
        }
        if (seatData.getFeatured() == null) {
            seatData.setFeatured(false);
        }
        if (seatData.getPublished() == null) {
            seatData.setPublished(true);
        }
        if (seatData.getSideAirbagSafeStitching() == null) {
            seatData.setSideAirbagSafeStitching(false);
        }
        if (seatData.getBulkWholesaleTierDiscountEligible() == null) {
            seatData.setBulkWholesaleTierDiscountEligible(false);
        }
        if (seatData.getStockAvailability() == null || seatData.getStockAvailability().isBlank()) {
            seatData.setStockAvailability("In Stock");
        }

        if (seatData.getSeatSku() == null || seatData.getSeatSku().isBlank()) {
            seatData.setSeatSku("SEAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }

        seat savedSeat = seatRepository.saveAndFlush(seatData);
        Long generatedId = savedSeat.getId();

        if (primaryImage != null && !primaryImage.isEmpty()) {
            savedSeat.setPrimarySeatPhoto(uploadSeatImage(generatedId, primaryImage));
        }

        if (galleryImages != null) {
            for (MultipartFile image : galleryImages) {
                if (image != null && !image.isEmpty()) {
                    savedSeat.addGalleryImage(uploadSeatImage(generatedId, image));
                }
            }
        }

        if (installedImages != null) {
            for (MultipartFile image : installedImages) {
                if (image != null && !image.isEmpty()) {
                    savedSeat.addInstalledImage(uploadSeatImage(generatedId, image));
                }
            }
        }

        if (stitchingImages != null) {
            for (MultipartFile image : stitchingImages) {
                if (image != null && !image.isEmpty()) {
                    savedSeat.addStitchingImage(uploadSeatImage(generatedId, image));
                }
            }
        }

        QrCodeRecord qr = createInitialQrForSeat(savedSeat);
        savedSeat.setQrCodeRecord(qr);

        return seatRepository.save(savedSeat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<seat> getAllSeats() {
        return seatRepository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public seat getSeatById(Long id) {
        return seatRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found with ID: " + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public seat getSeatByIdOrSku(String idOrSku) {
        if (idOrSku == null || idOrSku.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seat identifier is required");
        }
        String trimmed = idOrSku.trim();
        try {
            Long numericId = Long.parseLong(trimmed);
            return getSeatById(numericId);
        } catch (NumberFormatException ignored) {
            return seatRepository.findBySeatSkuIgnoreCaseAndDeletedFalse(trimmed)
                    .or(() -> qrCodeRepository.findByQrIdIgnoreCaseAndDeletedFalse(trimmed)
                            .map(QrCodeRecord::getSeat)
                            .filter(s -> s != null && !Boolean.TRUE.equals(s.getDeleted())))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Seat not found with identifier: " + trimmed
                    ));
        }
    }

    @Override
    public seat updateSeat(
            Long id,
            seat seatData,
            MultipartFile primaryImage,
            List<MultipartFile> galleryImages,
            List<MultipartFile> installedImages,
            List<MultipartFile> stitchingImages) {

        seat existingSeat = getSeatById(id);

        if (seatData.getSeatProductName() != null) {
            existingSeat.setSeatProductName(seatData.getSeatProductName());
        }
        if (seatData.getCompatibleCarBrand() != null) {
            existingSeat.setCompatibleCarBrand(seatData.getCompatibleCarBrand());
        }
        if (seatData.getCompatibleCarModel() != null) {
            existingSeat.setCompatibleCarModel(seatData.getCompatibleCarModel());
        }
        if (seatData.getEditionFitmentVariant() != null) {
            existingSeat.setEditionFitmentVariant(seatData.getEditionFitmentVariant());
        }
        if (seatData.getModelYearSupport() != null) {
            existingSeat.setModelYearSupport(seatData.getModelYearSupport());
        }
        if (seatData.getProductionBatchCode() != null) {
            existingSeat.setProductionBatchCode(seatData.getProductionBatchCode());
        }
        if (seatData.getFactoryCadPatternSku() != null) {
            existingSeat.setFactoryCadPatternSku(seatData.getFactoryCadPatternSku());
        }

        if (seatData.getMaterialGrade() != null) {
            existingSeat.setMaterialGrade(seatData.getMaterialGrade());
        }
        if (seatData.getSeatingLayout() != null) {
            existingSeat.setSeatingLayout(seatData.getSeatingLayout());
        }
        if (seatData.getFoamCushionDensity() != null) {
            existingSeat.setFoamCushionDensity(seatData.getFoamCushionDensity());
        }
        if (seatData.getWarrantyCoverage() != null) {
            existingSeat.setWarrantyCoverage(seatData.getWarrantyCoverage());
        }
        if (seatData.getSeatCategory() != null) {
            existingSeat.setSeatCategory(seatData.getSeatCategory());
        }
        if (seatData.getColorPipingFinish() != null) {
            existingSeat.setColorPipingFinish(seatData.getColorPipingFinish());
        }
        if (seatData.getStitchingPattern() != null) {
            existingSeat.setStitchingPattern(seatData.getStitchingPattern());
        }
        if (seatData.getNumberOfSeats() != null) {
            existingSeat.setNumberOfSeats(seatData.getNumberOfSeats());
        }
        if (seatData.getSideAirbagSafeStitching() != null) {
            existingSeat.setSideAirbagSafeStitching(seatData.getSideAirbagSafeStitching());
        }

        if (seatData.getSellingPrice() != null) {
            existingSeat.setSellingPrice(seatData.getSellingPrice());
        }
        if (seatData.getOriginalMrp() != null) {
            existingSeat.setOriginalMrp(seatData.getOriginalMrp());
        }
        if (seatData.getDiscount() != null) {
            existingSeat.setDiscount(seatData.getDiscount());
        }
        if (seatData.getMoqOrderRule() != null) {
            existingSeat.setMoqOrderRule(seatData.getMoqOrderRule());
        }
        if (seatData.getBulkWholesaleTierDiscountEligible() != null) {
            existingSeat.setBulkWholesaleTierDiscountEligible(seatData.getBulkWholesaleTierDiscountEligible());
        }

        if (seatData.getCarSeatDescription() != null) {
            existingSeat.setCarSeatDescription(seatData.getCarSeatDescription());
        }
        if (seatData.getHighlights() != null) {
            existingSeat.setHighlights(seatData.getHighlights());
        }
        if (seatData.getBatchCondition() != null) {
            existingSeat.setBatchCondition(seatData.getBatchCondition());
        }
        if (seatData.getStockAvailability() != null) {
            existingSeat.setStockAvailability(seatData.getStockAvailability());
        }
        if (seatData.getFeatured() != null) {
            existingSeat.setFeatured(seatData.getFeatured());
        }
        if (seatData.getPublished() != null) {
            existingSeat.setPublished(seatData.getPublished());
            if (existingSeat.getQrCodeRecord() != null) {
                existingSeat.getQrCodeRecord().setStatus(
                        Boolean.TRUE.equals(seatData.getPublished()) ? "Active" : "Inactive"
                );
            }
        }

        if (primaryImage != null && !primaryImage.isEmpty()) {
            existingSeat.setPrimarySeatPhoto(uploadSeatImage(id, primaryImage));
        }

        if (galleryImages != null) {
            for (MultipartFile image : galleryImages) {
                if (image != null && !image.isEmpty()) {
                    existingSeat.addGalleryImage(uploadSeatImage(id, image));
                }
            }
        }

        if (installedImages != null) {
            for (MultipartFile image : installedImages) {
                if (image != null && !image.isEmpty()) {
                    existingSeat.addInstalledImage(uploadSeatImage(id, image));
                }
            }
        }

        if (stitchingImages != null) {
            for (MultipartFile image : stitchingImages) {
                if (image != null && !image.isEmpty()) {
                    existingSeat.addStitchingImage(uploadSeatImage(id, image));
                }
            }
        }

        return seatRepository.save(existingSeat);
    }

    @Override
    public void deleteSeat(Long id) {
        seat existingSeat = getSeatById(id);
        existingSeat.setDeleted(true);
        if (existingSeat.getQrCodeRecord() != null) {
            existingSeat.getQrCodeRecord().setStatus("Archived");
            existingSeat.getQrCodeRecord().setDeleted(true);
        }
        seatRepository.save(existingSeat);
    }

    @Override
    public void bulkDeleteSeats(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            seatRepository.findByIdAndDeletedFalse(id).ifPresent(s -> {
                s.setDeleted(true);
                if (s.getQrCodeRecord() != null) {
                    s.getQrCodeRecord().setStatus("Archived");
                    s.getQrCodeRecord().setDeleted(true);
                }
                seatRepository.save(s);
            });
        }
    }

    @Override
    public seat incrementView(String idOrSku) {
        seat existingSeat = getSeatByIdOrSku(idOrSku);
        long current = existingSeat.getViews() != null ? existingSeat.getViews() : 0L;
        existingSeat.setViews(current + 1L);
        return seatRepository.save(existingSeat);
    }
}
