
package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.Entity.User;
import com.NexoraTech.Nexora.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;


import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        // Fetch user from database
        User user = userRepository.findByEmail(
                email.trim().toLowerCase()
        ).orElseThrow(() ->
                new UsernameNotFoundException(
                        "User not found: " + email
                )
        );

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new DisabledException("Account is inactive");
        }


        String role = user.getRole().toUpperCase();

        if (!role.equals("ADMIN")
                && !role.equals("CLIENT")
                && !role.equals("DEALER")) {

            throw new UsernameNotFoundException("Invalid user role");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities("ROLE_" + role)
                .build();
    }
}
