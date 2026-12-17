package team.foodlog.backend.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "photo-storage.cloudinary")
public record CloudinaryProperties(

        String cloudName,

        String apiKey,

        String apiSecret

) {}
