package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.Entity.Booking;
import com.NexoraTech.Nexora.Entity.Enquiry;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final seatRepository seatRepository;
    private final CarBrandRepository carBrandRepository;
    private final SeatCategoryRepository categoryRepository;
    private final CustomerRepository customerRepository;
    private final EnquiryRepository enquiryRepository;
    private final BookingRepository bookingRepository;
    private final QrCodeRepository qrCodeRepository;
    private final WarrantyRepository warrantyRepository;

    public Map<String, Object> getDashboardStats() {
        List<seat> seats = seatRepository.findByDeletedFalseOrderByCreatedAtDesc();
        List<Enquiry> enquiries = enquiryRepository.findByDeletedFalseOrderByCreatedAtDesc();
        List<Booking> bookings = bookingRepository.findByDeletedFalseOrderByCreatedAtDesc();

        long inStock = seats.stream()
                .filter(s -> "In Stock".equalsIgnoreCase(s.getStockAvailability()) && Boolean.TRUE.equals(s.getPublished()))
                .count();
        long madeToOrder = seats.stream()
                .filter(s -> "Made to Order".equalsIgnoreCase(s.getStockAvailability()))
                .count();
        long outOfStock = seats.stream()
                .filter(s -> "Out of Stock".equalsIgnoreCase(s.getStockAvailability()))
                .count();
        long draft = seats.stream()
                .filter(s -> Boolean.FALSE.equals(s.getPublished()))
                .count();

        long pendingEnquiries = enquiries.stream()
                .filter(e -> "Pending".equalsIgnoreCase(e.getStatus()))
                .count();

        BigDecimal activeCatalogValue = seats.stream()
                .filter(s -> Boolean.TRUE.equals(s.getPublished())
                        && !"Out of Stock".equalsIgnoreCase(s.getStockAvailability()))
                .map(s -> s.getSellingPrice() != null ? s.getSellingPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalViews = seats.stream()
                .mapToLong(s -> s.getViews() != null ? s.getViews() : 0L)
                .sum();

        Map<String, Long> categoryDistribution = seats.stream()
                .collect(Collectors.groupingBy(
                        s -> (s.getSeatCategory() != null && !s.getSeatCategory().isBlank())
                                ? s.getSeatCategory()
                                : "Uncategorized",
                        Collectors.counting()
                ));

        List<String> bookingStatuses = List.of("Pending", "Approved", "Completed", "Cancelled", "Rejected");
        List<Map<String, Object>> bookingStats = new ArrayList<>();
        for (String status : bookingStatuses) {
            long count = bookings.stream()
                    .filter(b -> status.equalsIgnoreCase(b.getStatus()))
                    .count();
            bookingStats.add(Map.of("status", status, "count", count));
        }

        List<seat> mostViewed = seats.stream()
                .sorted(Comparator.comparingLong((seat s) -> s.getViews() != null ? s.getViews() : 0L).reversed())
                .limit(4)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSeats", seats.size());
        result.put("inStock", inStock);
        result.put("madeToOrder", madeToOrder);
        result.put("outOfStock", outOfStock);
        result.put("draft", draft);
        result.put("totalBrands", carBrandRepository.findByDeletedFalse().size());
        result.put("totalCategories", categoryRepository.findByDeletedFalseOrderByCreatedAtDesc().size());
        result.put("totalCustomers", customerRepository.countByDeletedFalse());
        result.put("totalEnquiries", enquiries.size());
        result.put("pendingEnquiries", pendingEnquiries);
        result.put("totalBookings", bookings.size());
        result.put("totalQrCodes", qrCodeRepository.findByDeletedFalseOrderByCreatedAtDesc().size());
        result.put("totalWarranties", warrantyRepository.countByDeletedFalse());
        result.put("totalViews", totalViews);
        result.put("activeCatalogValue", activeCatalogValue);
        result.put("categoryDistribution", categoryDistribution);
        result.put("bookingStats", bookingStats);
        result.put("recentSeats", seats.stream().limit(4).toList());
        result.put("mostViewedSeats", mostViewed);
        result.put("recentEnquiries", enquiries.stream().limit(4).toList());
        result.put("latestBookings", bookings.stream().limit(4).toList());

        return result;
    }

    public List<Map<String, Object>> getMonthlyAnalytics() {
        List<Booking> bookings = bookingRepository.findByDeletedFalseOrderByCreatedAtDesc();
        List<Enquiry> enquiries = enquiryRepository.findByDeletedFalseOrderByCreatedAtDesc();

        Map<String, Map<String, Object>> byMonth = new LinkedHashMap<>();

        for (Booking b : bookings) {
            if (b.getCreatedAt() == null) continue;
            String key = b.getCreatedAt().getYear() + "-" + String.format("%02d", b.getCreatedAt().getMonthValue());
            String label = b.getCreatedAt().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            Map<String, Object> row = byMonth.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("month", label);
                m.put("sales", 0L);
                m.put("revenue", BigDecimal.ZERO);
                m.put("enquiries", 0L);
                m.put("bookings", 0L);
                return m;
            });
            row.put("bookings", (Long) row.get("bookings") + 1L);
            if ("Approved".equalsIgnoreCase(b.getStatus()) || "Completed".equalsIgnoreCase(b.getStatus())) {
                long qty = b.getQuantity() != null ? b.getQuantity() : 1L;
                row.put("sales", (Long) row.get("sales") + qty);
                if (b.getTotalAmount() != null) {
                    row.put("revenue", ((BigDecimal) row.get("revenue")).add(b.getTotalAmount()));
                }
            }
        }

        for (Enquiry e : enquiries) {
            if (e.getCreatedAt() == null) continue;
            String key = e.getCreatedAt().getYear() + "-" + String.format("%02d", e.getCreatedAt().getMonthValue());
            String label = e.getCreatedAt().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            Map<String, Object> row = byMonth.computeIfAbsent(key, k -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("month", label);
                m.put("sales", 0L);
                m.put("revenue", BigDecimal.ZERO);
                m.put("enquiries", 0L);
                m.put("bookings", 0L);
                return m;
            });
            row.put("enquiries", (Long) row.get("enquiries") + 1L);
        }

        return byMonth.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(Map.Entry::getValue)
                .toList();
    }
}
