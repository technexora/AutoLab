package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.SettingsRequest;
import com.NexoraTech.Nexora.Entity.AppSettings;
import com.NexoraTech.Nexora.Service.AppSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class AppSettingsController {

    private final AppSettingsService service;

    @GetMapping
    public ResponseEntity<AppSettings> getSettings() {
        return ResponseEntity.ok(service.getOrCreateSettings());
    }

    @PutMapping
    public ResponseEntity<AppSettings> updateSettings(@RequestBody SettingsRequest request) {
        return ResponseEntity.ok(service.updateSettings(request));
    }

    @PostMapping(value = "/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AppSettings> uploadLogo(@RequestParam("logo") MultipartFile logo) {
        return ResponseEntity.ok(service.uploadLogo(logo));
    }
}
