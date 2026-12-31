package com.NexoraTech.Nexora.Controller;

import com.NexoraTech.Nexora.DTO.ForgotPasswordRequest;
import com.NexoraTech.Nexora.DTO.LoginRequest;
import com.NexoraTech.Nexora.DTO.LoginResponse;
import com.NexoraTech.Nexora.Entity.User;
import com.NexoraTech.Nexora.Repository.UserRepository;
import com.NexoraTech.Nexora.Security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails);

        String role = userDetails.getAuthorities()
                .stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse("CLIENT");

        User dbUser = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

        if (dbUser != null) {
            return ResponseEntity.ok(new LoginResponse(
                    token,
                    dbUser.getId(),
                    dbUser.getFullName(),
                    dbUser.getEmail(),
                    role,
                    dbUser.getStatus()
            ));
        }

        return ResponseEntity.ok(new LoginResponse(token, userDetails.getUsername(), role));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "If an account exists for that email, administration reset instructions have been dispatched."
        ));
    }
}
