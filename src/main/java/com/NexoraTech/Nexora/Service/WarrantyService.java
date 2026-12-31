package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.WarrantyRequest;
import com.NexoraTech.Nexora.DTO.WarrantyUpdateRequest;
import com.NexoraTech.Nexora.Entity.QrCodeRecord;
import com.NexoraTech.Nexora.Entity.Warranty;
import com.NexoraTech.Nexora.Entity.seat;
import com.NexoraTech.Nexora.Repository.QrCodeRepository;
import com.NexoraTech.Nexora.Repository.WarrantyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class WarrantyService {

    private final WarrantyRepository warrantyRepository;
    private final seatService seatService;
    private final QrCodeRepository qrCodeRepository;
    private final CustomerService customerService;

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("Active", "Pending Verification", "Expired", "Claimed", "Rejected");

    private String generateCode() {
        int year = Year.now().getValue();
        long num = 1001L + warrantyRepository.count();
        String code = "WRN-" + year + "-" + num;
        while (warrantyRepository.findByWarrantyCodeIgnoreCaseAndDeletedFalse(code).isPresent()) {
            num++;
            code = "WRN-" + year + "-" + num;
        }
        return code;
    }

    private LocalDate calculateExpiryDate(LocalDate purchaseDate, String coverage) {
        LocalDate base = purchaseDate != null ? purchaseDate : LocalDate.now();
        if (coverage == null || coverage.isBlank()) {
            return base.plusYears(1);
        }
        Matcher yearMatcher = Pattern.compile("(\\d+)\\s*(year|yr)", Pattern.CASE_INSENSITIVE).matcher(coverage);
        if (yearMatcher.find()) {
            int years = Integer.parseInt(yearMatcher.group(1));
            return base.plusYears(Math.max(1, years));
        }
        Matcher monthMatcher = Pattern.compile("(\\d+)\\s*(month|mo)", Pattern.CASE_INSENSITIVE).matcher(coverage);
        if (monthMatcher.find()) {
            int months = Integer.parseInt(monthMatcher.group(1));
            return base.plusMonths(Math.max(1, months));
        }
        return base.plusYears(1);
    }

    @Transactional(readOnly = true)
    public List<Warranty> getAll() {
        return warrantyRepository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Warranty> getByEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }
        return warrantyRepository.findByEmailIgnoreCaseAndDeletedFalseOrderByCreatedAtDesc(email.trim());
    }

    @Transactional(readOnly = true)
    public Warranty getByIdOrCode(String idOrCode) {
        if (idOrCode == null || idOrCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Warranty identifier is required");
        }
        String trimmed = idOrCode.trim();
        try {
            Long id = Long.parseLong(trimmed);
            return warrantyRepository.findByIdAndDeletedFalse(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Warranty not found: " + trimmed));
        } catch (NumberFormatException ignored) {
            return warrantyRepository.findByWarrantyCodeIgnoreCaseAndDeletedFalse(trimmed)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Warranty not found: " + trimmed));
        }
    }

    public Warranty registerWarranty(WarrantyRequest request) {
        if (request.getSeatId() == null || request.getSeatId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product / Seat ID is required");
        }
        if (request.getUserName() == null || request.getUserName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User name is required");
        }
        if (request.getMobileNumber() == null || request.getMobileNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mobile number is required");
        }
        String mobileDigits = request.getMobileNumber().replaceAll("\\D", "");
        if (mobileDigits.length() < 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please enter a valid mobile number (at least 10 digits)");
        }
        if (request.getEmail() == null || request.getEmail().isBlank() || !request.getEmail().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please enter a valid email address");
        }
        if (request.getAadhaarNumber() == null || request.getAadhaarNumber().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aadhaar number is required");
        }
        String aadhaarDigits = request.getAadhaarNumber().replaceAll("\\D", "");
        if (aadhaarDigits.length() != 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aadhaar number must be exactly 12 digits");
        }

        seat product = seatService.getSeatByIdOrSku(request.getSeatId().trim());
        QrCodeRecord qr = qrCodeRepository.findBySeatIdAndDeletedFalse(product.getId()).orElse(null);

        LocalDate purchaseDate = request.getPurchaseDate() != null ? request.getPurchaseDate() : LocalDate.now();
        LocalDate expiryDate = calculateExpiryDate(purchaseDate, product.getWarrantyCoverage());

        Warranty warranty = new Warranty();
        warranty.setWarrantyCode(generateCode());
        warranty.setSeat(product);

        // Product snapshot (safe fallbacks if older seat record had blank fields)
        String safeName = (product.getSeatProductName() != null && !product.getSeatProductName().isBlank())
                ? product.getSeatProductName().trim()
                : ("Custom Car Seat Set #" + product.getId());
        String safeBrand = (product.getCompatibleCarBrand() != null && !product.getCompatibleCarBrand().isBlank())
                ? product.getCompatibleCarBrand().trim()
                : "Universal";
        String safeModel = (product.getCompatibleCarModel() != null && !product.getCompatibleCarModel().isBlank())
                ? product.getCompatibleCarModel().trim()
                : "Custom Fit";

        warranty.setProductId(product.getId());
        warranty.setProductSku(product.getSeatSku());
        warranty.setProductName(safeName);
        warranty.setProductBrand(safeBrand);
        warranty.setProductModel(safeModel);
        warranty.setProductCategory(product.getSeatCategory());
        warranty.setProductMaterial(product.getMaterialGrade());
        warranty.setProductColor(product.getColorPipingFinish());
        warranty.setStitchingPattern(product.getStitchingPattern());
        warranty.setProductPrice(product.getSellingPrice());
        warranty.setWarrantyCoverage(product.getWarrantyCoverage() != null && !product.getWarrantyCoverage().isBlank()
                ? product.getWarrantyCoverage()
                : "1 Year Standard Warranty");
        warranty.setQrId(request.getQrId() != null && !request.getQrId().isBlank()
                ? request.getQrId().trim()
                : (qr != null ? qr.getQrId() : "QR-" + product.getId()));
        warranty.setPrimaryProductImage(product.getPrimarySeatPhoto());

        // User details
        warranty.setUserName(request.getUserName().trim());
        warranty.setMobileNumber(request.getMobileNumber().trim());
        warranty.setEmail(request.getEmail().trim().toLowerCase());
        warranty.setAadhaarNumber(aadhaarDigits);

        // Vehicle & purchase info
        warranty.setCarModel(request.getCarModel() != null && !request.getCarModel().isBlank()
                ? request.getCarModel().trim()
                : product.getCompatibleCarModel());
        warranty.setCarRegistrationNo(request.getCarRegistrationNo() != null
                ? request.getCarRegistrationNo().trim().toUpperCase()
                : null);
        warranty.setPurchaseDate(purchaseDate);
        warranty.setExpiryDate(expiryDate);
        warranty.setInvoiceNumber(request.getInvoiceNumber() != null ? request.getInvoiceNumber().trim() : null);
        warranty.setDealerName(request.getDealerName() != null ? request.getDealerName().trim() : null);
        warranty.setCityAddress(request.getCityAddress() != null ? request.getCityAddress().trim() : null);

        warranty.setStatus("Active");
        warranty.setDeleted(false);

        Warranty saved = warrantyRepository.save(warranty);
        customerService.ensureCustomerExists(saved.getUserName(), saved.getEmail(), saved.getMobileNumber());
        return saved;
    }

    public Warranty update(String idOrCode, WarrantyUpdateRequest request) {
        Warranty warranty = getByIdOrCode(idOrCode);

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String status = request.getStatus().trim();
            if (!ALLOWED_STATUSES.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid warranty status: " + status);
            }
            warranty.setStatus(status);
        }
        if (request.getExpiryDate() != null) {
            warranty.setExpiryDate(request.getExpiryDate());
        }
        if (request.getAdminRemarks() != null) {
            warranty.setAdminRemarks(request.getAdminRemarks().trim());
        }

        return warrantyRepository.save(warranty);
    }

    public void delete(String idOrCode) {
        Warranty warranty = getByIdOrCode(idOrCode);
        warranty.setDeleted(true);
        warrantyRepository.save(warranty);
    }
}
