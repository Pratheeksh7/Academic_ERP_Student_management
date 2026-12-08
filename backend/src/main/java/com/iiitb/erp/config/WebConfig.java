package com.iiitb.erp.config;

import com.iiitb.erp.service.PhotoStorageService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Serves saved photographs: GET /uploads/<uuid>.jpg (file names are random UUIDs). */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final PhotoStorageService photoStorage;

    public WebConfig(PhotoStorageService photoStorage) {
        this.photoStorage = photoStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = photoStorage.getUploadDir().toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/" + PhotoStorageService.URL_PREFIX + "**")
                .addResourceLocations(location);
    }
}
