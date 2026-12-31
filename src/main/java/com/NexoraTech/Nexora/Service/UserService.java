package com.NexoraTech.Nexora.Service;
import com.NexoraTech.Nexora.DTO.CreateUserRequest;

import com.NexoraTech.Nexora.Entity.User;
import com.NexoraTech.Nexora.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User createUser(CreateUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists"
            );
        }

        if (request.getPassword() == null ||
                request.getPassword().length() < 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must contain at least 6 characters"
            );
        }

        String role = request.getRole().toUpperCase();

        if (!Set.of("ADMIN", "CLIENT", "DEALER").contains(role)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid role"
            );
        }

        String status = request.getStatus().toUpperCase();

        if (!Set.of("ACTIVE", "INACTIVE").contains(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid account status"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        user.setRole(role);
        user.setStatus(status);
        user.setCompanyTitle(request.getCompanyTitle());
        user.setAddress(request.getAddress());

        // Never save plain text password
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        return userRepository.save(user);
    }
}

