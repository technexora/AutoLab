package com.NexoraTech.Nexora.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Explicit SPA fallback controller for the React/Vite frontend bundled in classpath:/static/.
 * Together with StaticResourceConfig's PathResourceResolver, refreshing any client route
 * serves index.html instead of a Whitelabel Error Page while keeping /api/** and /uploads/** untouched.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/login",
            "/signup",
            "/register",
            "/about",
            "/contact",
            "/privacy-policy",
            "/terms",
            "/inventory",
            "/seats",
            "/seats/**",
            "/cars/**",
            "/warranty/**",
            "/qr/**",
            "/user",
            "/user/**",
            "/admin",
            "/admin/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
