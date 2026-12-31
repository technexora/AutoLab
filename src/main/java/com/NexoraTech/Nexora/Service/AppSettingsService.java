package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.SettingsRequest;
import com.NexoraTech.Nexora.Entity.AppSettings;
import com.NexoraTech.Nexora.Repository.AppSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class AppSettingsService {

    private final AppSettingsRepository repository;
    private final FileStorageService fileStorageService;

    public AppSettings getOrCreateSettings() {
        return repository.findAll().stream().findFirst().orElseGet(() -> {
            AppSettings defaults = new AppSettings();
            defaults.setCompanyName("Autolab SeatCraft");
            defaults.setTagline("Custom Automotive Car Seats & Precision Upholstery");
            defaults.setWebsiteUrl("https://autolabseatcraft.com");
            defaults.setEmail("sales@autolabseatcraft.com");
            defaults.setPhone("+91 92514 64040");
            defaults.setAddress("Industrial Estate, Jaipur Road, Sikar, Rajasthan 332001");
            defaults.setWorkingHours("Mon – Sat: 9:30 AM – 7:30 PM | Sun: Factory Showroom Open 10 AM – 4 PM");
            defaults.setCurrency("INR");
            defaults.setNotifyNewEnquiry(true);
            defaults.setNotifyNewBooking(true);
            defaults.setNotifyQrScans(true);
            defaults.setTwoFactorRequired(true);
            defaults.setSessionTimeoutMinutes(60);
            return repository.save(defaults);
        });
    }

    public AppSettings updateSettings(SettingsRequest request) {
        AppSettings settings = getOrCreateSettings();

        if (request.getCompanyName() != null) settings.setCompanyName(request.getCompanyName());
        if (request.getTagline() != null) settings.setTagline(request.getTagline());
        if (request.getWebsiteUrl() != null) settings.setWebsiteUrl(request.getWebsiteUrl());
        if (request.getEmail() != null) settings.setEmail(request.getEmail());
        if (request.getPhone() != null) settings.setPhone(request.getPhone());
        if (request.getAddress() != null) settings.setAddress(request.getAddress());
        if (request.getWorkingHours() != null) settings.setWorkingHours(request.getWorkingHours());
        if (request.getCurrency() != null) settings.setCurrency(request.getCurrency());
        if (request.getNotifyNewEnquiry() != null) settings.setNotifyNewEnquiry(request.getNotifyNewEnquiry());
        if (request.getNotifyNewBooking() != null) settings.setNotifyNewBooking(request.getNotifyNewBooking());
        if (request.getNotifyQrScans() != null) settings.setNotifyQrScans(request.getNotifyQrScans());
        if (request.getTwoFactorRequired() != null) settings.setTwoFactorRequired(request.getTwoFactorRequired());
        if (request.getSessionTimeoutMinutes() != null) settings.setSessionTimeoutMinutes(request.getSessionTimeoutMinutes());

        return repository.save(settings);
    }

    public AppSettings uploadLogo(MultipartFile logo) {
        AppSettings settings = getOrCreateSettings();
        String logoPath = fileStorageService.storeImage(logo, "settings");
        if (logoPath != null) {
            settings.setLogoUrl(logoPath);
        }
        return repository.save(settings);
    }
}
