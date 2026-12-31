package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.Entity.seat;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface seatService {

    seat createSeat(
            seat seatData,
            MultipartFile primaryImage,
            List<MultipartFile> galleryImages,
            List<MultipartFile> installedImages,
            List<MultipartFile> stitchingImages
    );

    List<seat> getAllSeats();

    seat getSeatById(Long id);

    seat getSeatByIdOrSku(String idOrSku);

    seat updateSeat(
            Long id,
            seat seatData,
            MultipartFile primaryImage,
            List<MultipartFile> galleryImages,
            List<MultipartFile> installedImages,
            List<MultipartFile> stitchingImages
    );

    void deleteSeat(Long id);

    void bulkDeleteSeats(List<Long> ids);

    seat incrementView(String idOrSku);
}
