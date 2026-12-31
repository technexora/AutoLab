package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.CustomerRequest;
import com.NexoraTech.Nexora.Entity.Customer;
import com.NexoraTech.Nexora.Entity.User;
import com.NexoraTech.Nexora.Repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository repository;

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("VIP", "Dealer Partner", "Active", "Inactive");

    private String generateCustomerCode() {
        long next = repository.count() + 1001L;
        return "USR-" + next;
    }

    @Transactional(readOnly = true)
    public List<Customer> getAll() {
        return repository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Customer getByIdOrCode(String idOrCode) {
        if (idOrCode == null || idOrCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer identifier is required");
        }
        String trimmed = idOrCode.trim();
        try {
            Long id = Long.parseLong(trimmed);
            return repository.findByIdAndDeletedFalse(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + trimmed));
        } catch (NumberFormatException ignored) {
            return repository.findByCustomerCodeIgnoreCaseAndDeletedFalse(trimmed)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + trimmed));
        }
    }

    public Customer create(CustomerRequest request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer name and email are required");
        }
        String email = request.getEmail().trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndDeletedFalse(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer already exists with email: " + email);
        }

        Customer customer = new Customer();
        customer.setCustomerCode(generateCustomerCode());
        customer.setName(request.getName().trim());
        customer.setEmail(email);
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        String status = request.getStatus() != null && ALLOWED_STATUSES.contains(request.getStatus().trim())
                ? request.getStatus().trim()
                : "Active";
        customer.setStatus(status);
        customer.setPreferredBrand(request.getPreferredBrand());
        customer.setNotes(request.getNotes());
        customer.setJoinedAt(LocalDate.now());
        customer.setDeleted(false);

        return repository.save(customer);
    }

    public Customer update(String idOrCode, CustomerRequest request) {
        Customer customer = getByIdOrCode(idOrCode);

        if (request.getName() != null && !request.getName().isBlank()) {
            customer.setName(request.getName().trim());
        }
        if (request.getPhone() != null) {
            customer.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            String status = request.getStatus().trim();
            if (!ALLOWED_STATUSES.contains(status)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid customer tier/status: " + status);
            }
            customer.setStatus(status);
        }
        if (request.getPreferredBrand() != null) {
            customer.setPreferredBrand(request.getPreferredBrand());
        }
        if (request.getNotes() != null) {
            customer.setNotes(request.getNotes());
        }

        return repository.save(customer);
    }

    public void delete(String idOrCode) {
        Customer customer = getByIdOrCode(idOrCode);
        customer.setDeleted(true);
        repository.save(customer);
    }

    public void syncFromUser(User user) {
        if (user == null || "ADMIN".equalsIgnoreCase(user.getRole())) {
            return;
        }
        String email = user.getEmail().trim().toLowerCase();
        Customer customer = repository.findByEmailIgnoreCaseAndDeletedFalse(email)
                .orElseGet(() -> {
                    Customer fresh = new Customer();
                    fresh.setCustomerCode(generateCustomerCode());
                    fresh.setJoinedAt(LocalDate.now());
                    fresh.setDeleted(false);
                    return fresh;
                });
        customer.setUser(user);
        customer.setName(user.getFullName());
        customer.setEmail(email);
        customer.setPhone(user.getPhone());
        customer.setAddress(user.getAddress());
        if ("DEALER".equalsIgnoreCase(user.getRole())) {
            customer.setStatus("Dealer Partner");
        } else if ("INACTIVE".equalsIgnoreCase(user.getStatus())) {
            customer.setStatus("Inactive");
        } else if (customer.getStatus() == null || customer.getStatus().isBlank()) {
            customer.setStatus("Active");
        }
        repository.save(customer);
    }

    public void ensureCustomerExists(String name, String email, String phone) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (repository.existsByEmailIgnoreCaseAndDeletedFalse(normalizedEmail)) {
            return;
        }
        Customer customer = new Customer();
        customer.setCustomerCode(generateCustomerCode());
        customer.setName(name != null && !name.isBlank() ? name.trim() : normalizedEmail);
        customer.setEmail(normalizedEmail);
        customer.setPhone(phone);
        customer.setStatus("Active");
        customer.setJoinedAt(LocalDate.now());
        customer.setDeleted(false);
        repository.save(customer);
    }
}
