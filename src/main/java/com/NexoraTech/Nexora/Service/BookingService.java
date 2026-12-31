package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.BookingRequest;
import com.NexoraTech.Nexora.DTO.BookingUpdateRequest;
import com.NexoraTech.Nexora.Entity.Booking;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.BookingRepository;
import com.NexoraTech.Nexora.Repository.seatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {

    private final BookingRepository repository;
    private final seatRepository seatRepository;
    private final CustomerService customerService;

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("Pending", "Approved", "Completed", "Rejected", "Cancelled");

    private String generateCode() {
        int year = Year.now().getValue();
        long num = 901L + repository.count();
        String code = "BKG-" + year + "-" + num;
        while (repository.findByBookingCodeIgnoreCaseAndDeletedFalse(code).isPresent()) {
            num++;
            code = "BKG-" + year + "-" + num;
        }
        return code;
    }

    private seat resolveSeat(String vehicleId) {
        if (vehicleId == null || vehicleId.isBlank()) {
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
    public List<Booking> getAll() {
        return repository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Booking> getByCustomerEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }
        return repository.findByCustomerEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(email.trim());
    }

    @Transactional(readOnly = true)
    public Booking getByIdOrCode(String idOrCode) {
        if (idOrCode == null || idOrCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking identifier is required");
        }
        String trimmed = idOrCode.trim();
        try {
            Long id = Long.parseLong(trimmed);
            return repository.findByIdAndDeletedFalse(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + trimmed));
        } catch (NumberFormatException ignored) {
            return repository.findByBookingCodeIgnoreCaseAndDeletedFalse(trimmed)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + trimmed));
        }
    }

    public Booking create(BookingRequest request) {
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name is required");
        }
        if (request.getCustomerEmail() == null || request.getCustomerEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer email is required");
        }
        if (request.getCustomerPhone() == null || request.getCustomerPhone().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer phone is required");
        }

        seat resolvedSeat = resolveSeat(request.getVehicleId());
        int qty = (request.getQuantity() != null && request.getQuantity() > 0) ? request.getQuantity() : 1;

        BigDecimal totalAmount = request.getTotalAmount();
        if (totalAmount == null && resolvedSeat != null && resolvedSeat.getSellingPrice() != null) {
            totalAmount = resolvedSeat.getSellingPrice().multiply(BigDecimal.valueOf(qty));
        }

        Booking booking = new Booking();
        booking.setBookingCode(generateCode());
        booking.setCustomerId(request.getCustomerId() != null && !request.getCustomerId().isBlank()
                ? request.getCustomerId().trim()
                : "GUEST");
        booking.setCustomerName(request.getCustomerName().trim());
        booking.setCustomerEmail(request.getCustomerEmail().trim().toLowerCase());
        booking.setCustomerPhone(request.getCustomerPhone().trim());
        booking.setSeat(resolvedSeat);
        booking.setVehicleId(request.getVehicleId());
        booking.setVehicleName(request.getVehicleName() != null && !request.getVehicleName().isBlank()
                ? request.getVehicleName().trim()
                : (resolvedSeat != null ? resolvedSeat.getSeatProductName() : "Car Seat Booking"));
        booking.setBookingType(request.getBookingType() != null && !request.getBookingType().isBlank()
                ? request.getBookingType().trim()
                : "Factory Fitment Bay Installation");
        booking.setBookingDate(LocalDate.now());
        booking.setAppointmentDate(request.getAppointmentDate() != null
                ? request.getAppointmentDate()
                : LocalDate.now().plusDays(1));
        booking.setAppointmentTime(request.getAppointmentTime() != null && !request.getAppointmentTime().isBlank()
                ? request.getAppointmentTime().trim()
                : "11:00 AM");
        booking.setQuantity(qty);
        booking.setTotalAmount(totalAmount);
        booking.setDeliveryMode(request.getDeliveryMode());
        booking.setCarModel(request.getCarModel());
        booking.setStatus("Pending");
        booking.setPaymentStatus(request.getPaymentStatus() != null && !request.getPaymentStatus().isBlank()
                ? request.getPaymentStatus().trim()
                : "Pending Confirmation");
        booking.setNotes(request.getNotes());
        booking.setDeleted(false);

        Booking saved = repository.save(booking);
        customerService.ensureCustomerExists(saved.getCustomerName(), saved.getCustomerEmail(), saved.getCustomerPhone());
        return saved;
    }

    public Booking update(String idOrCode, BookingUpdateRequest request, boolean isAdmin, String callerEmail) {
        Booking booking = getByIdOrCode(idOrCode);

        if (!isAdmin) {
            if (callerEmail == null || !booking.getCustomerEmail().equalsIgnoreCase(callerEmail)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only cancel your own booking.");
            }
            if (request.getStatus() != null && !"Cancelled".equalsIgnoreCase(request.getStatus().trim())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins can set status to: " + request.getStatus());
            }
            booking.setStatus("Cancelled");
            return repository.save(booking);
        }

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String status = request.getStatus().trim();
            if (!ALLOWED_STATUSES.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid booking status: " + status);
            }
            booking.setStatus(status);
        }
        if (request.getPaymentStatus() != null && !request.getPaymentStatus().isBlank()) {
            booking.setPaymentStatus(request.getPaymentStatus().trim());
        }
        if (request.getAppointmentDate() != null) {
            booking.setAppointmentDate(request.getAppointmentDate());
        }
        if (request.getAppointmentTime() != null && !request.getAppointmentTime().isBlank()) {
            booking.setAppointmentTime(request.getAppointmentTime().trim());
        }
        if (request.getNotes() != null) {
            booking.setNotes(request.getNotes());
        }

        return repository.save(booking);
    }

    public void delete(String idOrCode) {
        Booking booking = getByIdOrCode(idOrCode);
        booking.setDeleted(true);
        repository.save(booking);
    }
}
