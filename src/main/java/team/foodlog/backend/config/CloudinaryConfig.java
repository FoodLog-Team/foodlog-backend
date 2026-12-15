package team.foodlog.backend.config;

import com.cloudinary.Cloudinary;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import team.foodlog.backend.properties.CloudinaryProperties;

@Configuration
@ConditionalOnProperty(
        prefix = "photo-storage", name = "provider", havingValue = "cloudinary",
        matchIfMissing = true
)
public class CloudinaryConfig {

    @Bean
    Cloudinary cloudinary(CloudinaryProperties properties) {
        if (isBlank(properties.cloudName())
                || isBlank(properties.apiKey()) || isBlank(properties.apiSecret())) {
            throw new IllegalStateException("Cloudinary configuration is incomplete");
        }

        return new Cloudinary(Map.of(
                "cloud_name", properties.cloudName(),
                "api_key", properties.apiKey(),
                "api_secret", properties.apiSecret(),
                "secure", true
        ));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
