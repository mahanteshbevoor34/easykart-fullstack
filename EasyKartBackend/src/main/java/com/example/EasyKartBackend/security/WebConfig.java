package com.example.EasyKartBackend.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * Configures static resource handling such as uploaded product images.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("Mapping /uploads/** to local uploads directory");
        registry.addResourceHandler("/uploads/product-images/**")
                .addResourceLocations("file:uploads/product-images/");
    }

}