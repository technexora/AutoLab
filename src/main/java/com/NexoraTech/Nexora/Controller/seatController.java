package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.BulkDeleteRequest;
import com.NexoraTech.Nexora.DTO.SeatRequest;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Service.seatService;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
public class seatController {

    private final seatService seatService;

    public seatController(seatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<seat> createSeat(
            @ModelAttribute SeatRequest request,
            @RequestParam(value = "primaryImage", required = false) MultipartFile primaryImage,
            @RequestParam(value = "galleryFiles", required = false) List<MultipartFile> galleryImages,
            @RequestParam(value = "installedFiles", required = false) List<MultipartFile> installedImages,
            @RequestParam(value = "stitchingFiles", required = false) List<MultipartFile> stitchingImages
    ) {
        seat seatData = new seat();
        BeanUtils.copyProperties(request, seatData);

        seat savedSeat = seatService.createSeat(
                seatData,
                primaryImage,
                galleryImages,
                installedImages,
                stitchingImages
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(savedSeat);
    }

    @GetMapping
    public ResponseEntity<List<seat>> getAllSeats() {
        return ResponseEntity.ok(seatService.getAllSeats());
    }

    @GetMapping("/{id}")
    public ResponseEntity<seat> getSeatById(@PathVariable String id) {
        return ResponseEntity.ok(seatService.getSeatByIdOrSku(id));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<seat> updateSeat(
            @PathVariable Long id,
            @ModelAttribute SeatRequest request,
            @RequestParam(value = "primaryImage", required = false) MultipartFile primaryImage,
            @RequestParam(value = "galleryFiles", required = false) List<MultipartFile> galleryImages,
            @RequestParam(value = "installedFiles", required = false) List<MultipartFile> installedImages,
            @RequestParam(value = "stitchingFiles", required = false) List<MultipartFile> stitchingImages
    ) {
        seat seatData = new seat();
        BeanUtils.copyProperties(request, seatData);

        seat updatedSeat = seatService.updateSeat(
                id,
                seatData,
                primaryImage,
                galleryImages,
                installedImages,
                stitchingImages
        );

        return ResponseEntity.ok(updatedSeat);
    }

    @PostMapping("/{id}/view")
    public ResponseEntity<Map<String, Object>> incrementSeatView(@PathVariable String id) {
        seat updated = seatService.incrementView(id);
        return ResponseEntity.ok(Map.of(
                "id", updated.getId(),
                "views", updated.getViews() != null ? updated.getViews() : 0L
        ));
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<Map<String, Object>> bulkDeleteSeats(@RequestBody BulkDeleteRequest request) {
        List<Long> ids = request != null ? request.getIds() : List.of();
        seatService.bulkDeleteSeats(ids);
        return ResponseEntity.ok(Map.of("message", ids.size() + " car seat(s) deleted successfully."));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSeat(@PathVariable Long id) {
        seatService.deleteSeat(id);
        return ResponseEntity.ok("Car seat deleted successfully!");
    }
}
