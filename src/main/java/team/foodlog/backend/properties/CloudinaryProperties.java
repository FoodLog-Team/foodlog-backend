package team.foodlog.backend.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "photo-storage.cloudinary")
@Validated
public record CloudinaryProperties(

        String cloudName,

        String apiKey,

        String apiSecret

) {}
