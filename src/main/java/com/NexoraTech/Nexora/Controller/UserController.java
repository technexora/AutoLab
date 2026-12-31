package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.ChangePasswordRequest;
import com.NexoraTech.Nexora.DTO.CreateUserRequest;
import com.NexoraTech.Nexora.DTO.UserResponse;
import com.NexoraTech.Nexora.Entity.User;
import com.NexoraTech.Nexora.Repository.UserRepository;
import com.NexoraTech.Nexora.Service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerService customerService;

    private static final Set<String> ROLES = Set.of("ADMIN", "CLIENT", "DEALER");
    private static final Set<String> STATUSES = Set.of("ACTIVE", "INACTIVE");

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getStatus(),
                user.getCompanyTitle(),
                user.getAddress(),
                user.getPhotoUrl(),
                user.getCreatedAt(),
                user.getModifiedAt(),
                user.getCreatedBy(),
                user.getModifiedBy()
        );
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority()));
    }

    // CREATE USER (Bootstrap first ADMIN when none exist; otherwise requires ADMIN role)
    @PostMapping
    public ResponseEntity<?> createUser(
            @RequestBody CreateUserRequest request,
            Authentication authentication) {

        boolean adminExists = userRepository.countByRoleIgnoreCase("ADMIN") > 0;
        if (adminExists && !isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Admin login required to create users. Pass Authorization: Bearer <admin-token>."));
        }

        if (request.getFullName() == null || request.getFullName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().length() < 6
                || request.getRole() == null || request.getStatus() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Please provide all required fields (password min 6 chars)."));
        }

        String email = request.getEmail().trim().toLowerCase();
        String role = request.getRole().trim().toUpperCase();
        String status = request.getStatus().trim().toUpperCase();

        if (!ROLES.contains(role)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid role. Allowed: ADMIN, CLIENT, DEALER"));
        }
        if (!STATUSES.contains(status)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid account status. Allowed: ACTIVE, INACTIVE"));
        }
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already exists"));
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setRole(role);
        user.setStatus(status);
        user.setCompanyTitle(request.getCompanyTitle());
        user.setAddress(request.getAddress());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        customerService.syncFromUser(savedUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToResponse(savedUser));
    }

    // GET ALL USERS (ADMIN)
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
        return ResponseEntity.ok(users);
    }

    // GET LOGGED-IN USER PROFILE
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authentication required."));
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(convertToResponse(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User profile not found.")));
    }

    // UPDATE LOGGED-IN USER PROFILE
    @PutMapping("/profile")
    public ResponseEntity<?> updateOwnProfile(
            Authentication authentication,
            @RequestBody CreateUserRequest request) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authentication required."));
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found."));
        }

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getCompanyTitle() != null) {
            user.setCompanyTitle(request.getCompanyTitle());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("message", "Password must contain at least 6 characters"));
            }
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updated = userRepository.save(user);
        customerService.syncFromUser(updated);
        return ResponseEntity.ok(convertToResponse(updated));
    }

    // CHANGE PASSWORD (AUTHENTICATED USER)
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @RequestBody ChangePasswordRequest request) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Authentication required."));
        }
        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "New password must be at least 6 characters."));
        }
        User user = userRepository.findByEmail(authentication.getName()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found."));
        }
        if (request.getCurrentPassword() != null && !request.getCurrentPassword().isBlank()
                && !passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Current password is incorrect."));
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("success", true, "message", "Password updated securely."));
    }

    // GET USER BY ID (ADMIN)
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(convertToResponse(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "User not found with ID: " + id)));
    }

    // UPDATE USER (ADMIN, OR SELF WITHOUT ROLE/STATUS ESCALATION)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestBody CreateUserRequest request,
            Authentication authentication) {

        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found with ID: " + id));
        }

        boolean admin = isAdmin(authentication);
        boolean isSelf = authentication != null && user.getEmail().equalsIgnoreCase(authentication.getName());
        if (!admin && !isSelf) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "You do not have permission to update this user."));
        }

        if (request.getFullName() == null || request.getFullName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Full name and email are required"));
        }

        String email = request.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(email) && userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already exists"));
        }

        if (admin) {
            if (request.getRole() == null || request.getStatus() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Role and status are required"));
            }
            String role = request.getRole().trim().toUpperCase();
            String status = request.getStatus().trim().toUpperCase();
            if (!ROLES.contains(role)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid role"));
            }
            if (!STATUSES.contains(status)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid account status"));
            }
            user.setRole(role);
            user.setStatus(status);
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setCompanyTitle(request.getCompanyTitle());
        user.setAddress(request.getAddress());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("message", "Password must contain at least 6 characters"));
            }
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        customerService.syncFromUser(updatedUser);

        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    // DELETE USER (ADMIN)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found with ID: " + id));
        }
        userRepository.delete(user);
        return ResponseEntity.ok("User deleted successfully");
    }
}
