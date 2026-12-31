package com.NexoraTech.Nexora.Webconfig;

import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*",
                "https://autolabfrontend.onrender.com",
                "https://*.onrender.com"
        ));

        configuration.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept"
        ));

        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // Allow internal forwards (e.g. SPA forward:/index.html) and error dispatches
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()

                        // Seats: public read + view increment, admin write
                        .requestMatchers(HttpMethod.GET, "/api/seats/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/seats/*/view").permitAll()
                        .requestMatchers("/api/seats/**").hasRole("ADMIN")

                        // Car Brands: public read, admin write
                        .requestMatchers(HttpMethod.GET, "/api/car-brands/**").permitAll()
                        .requestMatchers("/api/car-brands/**").hasRole("ADMIN")

                        // Seat Categories: public read, admin write
                        .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
                        .requestMatchers("/api/categories/**").hasRole("ADMIN")

                        // QR Codes: public lookup & scan, admin registry & generation
                        .requestMatchers(HttpMethod.POST, "/api/qr/scan/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/qr").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/qr/**").permitAll()
                        .requestMatchers("/api/qr/**").hasRole("ADMIN")

                        // Settings: public read, admin update
                        .requestMatchers(HttpMethod.GET, "/api/settings").permitAll()
                        .requestMatchers("/api/settings/**").hasRole("ADMIN")

                        // Enquiries: public submit, auth read (filtered in controller), admin mutate
                        .requestMatchers(HttpMethod.POST, "/api/enquiries").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/enquiries/**").authenticated()
                        .requestMatchers("/api/enquiries/**").hasRole("ADMIN")

                        // Bookings: public submit, auth read/cancel (enforced in controller), admin delete
                        .requestMatchers(HttpMethod.POST, "/api/bookings").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/bookings/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/bookings/**").authenticated()
                        .requestMatchers("/api/bookings/**").hasRole("ADMIN")

                        // Warranties: public registration from QR scan, auth /my, admin management
                        .requestMatchers(HttpMethod.POST, "/api/warranties").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/warranties/my").authenticated()
                        .requestMatchers("/api/warranties/**").hasRole("ADMIN")

                        // Customers & Dashboard: admin only
                        .requestMatchers("/api/customers/**").hasRole("ADMIN")
                        .requestMatchers("/api/dashboard/**").hasRole("ADMIN")

                        // Recent views: authenticated
                        .requestMatchers("/api/recent-views/**").authenticated()

                        // Users: first-admin bootstrap checked inside controller, profile/password/self-update authenticated, rest admin only
                        .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                        .requestMatchers("/api/users/profile", "/api/users/change-password").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/*").authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // Lock down any other /api/** endpoints
                        .requestMatchers("/api/**").authenticated()

                        // Allow all frontend static assets & React SPA client-side routes (GET)
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/assets/**",
                                "/images/**",
                                "/**"
                        ).permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
