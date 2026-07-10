package com.yoevent.event_service.infrastructure.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Map;



@Configuration
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name:placeholder}")
    private String cloudName;

    @Value("${cloudinary.api-key:placeholder}")
    private String apiKey;

    @Value("${cloudinary.api-secret:placeholder}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        return new Cloudinary(Map.of(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }
}