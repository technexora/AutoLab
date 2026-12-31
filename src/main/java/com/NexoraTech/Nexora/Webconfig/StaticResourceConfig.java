package com.NexoraTech.Nexora.Webconfig;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private static final Set<String> STATIC_EXTENSIONS = Set.of(
            "js", "mjs", "css", "map", "json",
            "png", "jpg", "jpeg", "gif", "webp", "svg", "ico",
            "woff", "woff2", "ttf", "eot", "otf",
            "pdf", "txt", "xml"
    );

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. Uploaded files served from local disk (uploads/)
        Path uploadDirectory = Paths.get("uploads")
                .toAbsolutePath()
                .normalize();
        String uploadPath = uploadDirectory.toUri().toString();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);

        // 2. React/Vite SPA static build served from classpath:/static/
        //    Any unknown client-side route (e.g. /admin/warranties, /seats/2, /warranty/scan/2)
        //    falls back to /static/index.html so browser refresh never returns a Whitelabel error.
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }

                        // Never intercept API, upload, or missing static file requests
                        String normalized = resourcePath == null ? "" : resourcePath.replaceAll("^/+", "");
                        if (normalized.equals("api")
                                || normalized.startsWith("api/")
                                || normalized.startsWith("uploads/")
                                || normalized.startsWith("assets/")
                                || normalized.startsWith("images/")) {
                            return null;
                        }

                        int lastDot = normalized.lastIndexOf('.');
                        int lastSlash = normalized.lastIndexOf('/');
                        if (lastDot > lastSlash && lastDot < normalized.length() - 1) {
                            String ext = normalized.substring(lastDot + 1).toLowerCase();
                            if (STATIC_EXTENSIONS.contains(ext)) {
                                return null;
                            }
                        }

                        Resource indexHtml = new ClassPathResource("/static/index.html");
                        return indexHtml.exists() ? indexHtml : null;
                    }
                });
    }
}
