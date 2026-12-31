package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.EnquiryRequest;
import com.NexoraTech.Nexora.DTO.EnquiryUpdateRequest;
import com.NexoraTech.Nexora.Entity.Enquiry;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.EnquiryRepository;
import com.NexoraTech.Nexora.Repository.seatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Year;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class EnquiryService {

    private final EnquiryRepository repository;
    private final seatRepository seatRepository;
    private final CustomerService customerService;

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("Pending", "In Progress", "Resolved");

    private String generateCode() {
        int year = Year.now().getValue();
        long num = 401L + repository.count();
        String code = "ENQ-" + year + "-" + num;
        while (repository.findByEnquiryCodeIgnoreCaseAndDeletedFalse(code).isPresent()) {
            num++;
            code = "ENQ-" + year + "-" + num;
        }
        return code;
    }

    private seat resolveSeat(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank() || "GENERAL".equalsIgnoreCase(vehicleId.trim())) {
            return null;
        }
        try {
            Long seatId = Long.parseLong(vehicleId.trim());
            return seatRepository.findByIdAndDeletedFalse(seatId).orElse(null);
        } catch (NumberFormatException ignored) {
            return seatRepository.findBySeatSkuIgnoreCaseAndDeletedFalse(vehicleId.trim()).orElse(null);
        }
    }

    @Transactional(readOnly = true)
    public List<Enquiry> getAll() {
        return repository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Enquiry> getByCustomerEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }
        return repository.findByCustomerEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(email.trim());
    }

    @Transactional(readOnly = true)
    public Enquiry getByIdOrCode(String idOrCode) {
        if (idOrCode == null || idOrCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enquiry identifier is required");
        }
        String trimmed = idOrCode.trim();
        try {
            Long id = Long.parseLong(trimmed);
            return repository.findByIdAndDeletedFalse(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry not found: " + trimmed));
        } catch (NumberFormatException ignored) {
            return repository.findByEnquiryCodeIgnoreCaseAndDeletedFalse(trimmed)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enquiry not found: " + trimmed));
        }
    }

    public Enquiry create(EnquiryRequest request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name is required");
        }
        if (request.getCustomerEmail() == null || request.getCustomerEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer email is required");
        }
        if (request.getCustomerPhone() == null || request.getCustomerPhone().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer phone is required");
        }
        if (request.getSubject() == null || request.getSubject().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Subject is required");
        }
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message is required");
        }

        seat resolvedSeat = resolveSeat(request.getVehicleId());

        Enquiry enquiry = new Enquiry();
        enquiry.setEnquiryCode(generateCode());
        enquiry.setCustomerId(request.getCustomerId() != null && !request.getCustomerId().isBlank()
                ? request.getCustomerId().trim()
                : "GUEST");
        enquiry.setCustomerName(request.getCustomerName().trim());
        enquiry.setCustomerEmail(request.getCustomerEmail().trim().toLowerCase());
        enquiry.setCustomerPhone(request.getCustomerPhone().trim());
        enquiry.setSeat(resolvedSeat);
        enquiry.setVehicleId(request.getVehicleId() != null && !request.getVehicleId().isBlank()
                ? request.getVehicleId().trim()
                : "GENERAL");
        enquiry.setVehicleName(request.getVehicleName() != null && !request.getVehicleName().isBlank()
                ? request.getVehicleName().trim()
                : (resolvedSeat != null ? resolvedSeat.getSeatProductName() : "Custom Car Seat Enquiry"));
        enquiry.setSubject(request.getSubject().trim());
        enquiry.setMessage(request.getMessage().trim());
        enquiry.setStatus("Pending");
        enquiry.setAdminRemarks("");
        enquiry.setDeleted(false);

        Enquiry saved = repository.save(enquiry);
        customerService.ensureCustomerExists(saved.getCustomerName(), saved.getCustomerEmail(), saved.getCustomerPhone());
        return saved;
    }

    public Enquiry update(String idOrCode, EnquiryUpdateRequest request) {
        Enquiry enquiry = getByIdOrCode(idOrCode);

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String status = request.getStatus().trim();
            if (!ALLOWED_STATUSES.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid enquiry status: " + status);
            }
            enquiry.setStatus(status);
        }
        if (request.getAdminRemarks() != null) {
            enquiry.setAdminRemarks(request.getAdminRemarks());
        }

        return repository.save(enquiry);
    }

    public void delete(String idOrCode) {
        Enquiry enquiry = getByIdOrCode(idOrCode);
        enquiry.setDeleted(true);
        repository.save(enquiry);
    }
}
