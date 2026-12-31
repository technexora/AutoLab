package com.NexoraTech.Nexora.Webconfig;

import com.NexoraTech.Nexora.Entity.QrCodeRecord;
import com.NexoraTech.Nexora.Entity.SeatCategory;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.QrCodeRepository;
import com.NexoraTech.Nexora.Repository.SeatCategoryRepository;
import com.NexoraTech.Nexora.Repository.seatRepository;
import com.NexoraTech.Nexora.Service.AppSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SeatCategoryRepository categoryRepository;
    private final AppSettingsService appSettingsService;
    private final seatRepository seatRepository;
    private final QrCodeRepository qrCodeRepository;
    private final Random random = new Random();

    @Override
    public void run(String... args) {
        // Ensure default settings row exists
        appSettingsService.getOrCreateSettings();

        // Seed default seat categories matching frontend only if table is empty
        if (categoryRepository.count() == 0) {
            List<SeatCategory> defaults = List.of(
                    buildCategory("Nappa Leatherette", "nappa-leatherette",
                            "Ultra-soft European grain faux leather with breathable comfort."),
                    buildCategory("Diamond Quilted", "diamond-quilted",
                            "Double-needle diamond cross-stitched luxury seat series."),
                    buildCategory("Perforated Sport", "perforated-sport",
                            "Honeycomb ventilated seat covers with aggressive side bolsters."),
                    buildCategory("7-Seater SUV Set", "7-seater-suv-set",
                            "Complete 3-row captain & bench upholstery for MPVs and SUVs."),
                    buildCategory("Bucket & Ergonomic", "bucket-ergonomic",
                            "Complete sculpted replacement & orthopedic bolster car seats."),
                    buildCategory("OEM Classic Fit", "oem-classic-fit",
                            "Factory-spec Mayur Shaka & vinyl covers for daily durability.")
            );
            categoryRepository.saveAll(defaults);
        }

        // Backfill real QR code rows for any existing seats that don't have one yet
        List<seat> allSeats = seatRepository.findByDeletedFalse();
        for (seat s : allSeats) {
            if (qrCodeRepository.findBySeatIdAndDeletedFalse(s.getId()).isEmpty()) {
                QrCodeRecord qr = new QrCodeRecord();
                qr.setQrId("QR-NXS-" + s.getId() + "-" + (10 + random.nextInt(90)));
                qr.setSeat(s);
                qr.setPayload("http://localhost:5173/warranty/scan/" + s.getId());
                qr.setStatus(Boolean.TRUE.equals(s.getPublished()) ? "Active" : "Inactive");
                qr.setScanCount(0L);
                qr.setGeneratedAt(LocalDateTime.now());
                qr.setDeleted(false);
                qrCodeRepository.save(qr);
            }
        }
    }

    private SeatCategory buildCategory(String name, String slug, String description) {
        SeatCategory c = new SeatCategory();
        c.setName(name);
        c.setSlug(slug);
        c.setDescription(description);
        c.setActive(true);
        c.setDeleted(false);
        return c;
    }
}
