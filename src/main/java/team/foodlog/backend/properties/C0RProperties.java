package team.foodlog.backend.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "c0r")
@Validated
public record C0RProperties(

        @NotBlank
        String baseUrl,

        @NotBlank
        String apiKey

) {}
