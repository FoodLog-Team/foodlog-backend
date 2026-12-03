package team.foodlog.backend.properties;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "groq")
@Validated
public record GroqProperties(

        @NotBlank
        String apiKey,

        @NotBlank
        String baseUrl,

        @NotBlank
        String model,

        @NotBlank
        @Pattern(regexp = "default|none|low|medium|high")
        String reasoningEffort,

        @NotNull
        @Min(1024)
        @Max(3072)
        Integer maxCompletionTokens,

        @NotNull
        @DecimalMin("0")
        @DecimalMax("2.0")
        BigDecimal temperature,

        @NotNull
        @DecimalMin("0.01")
        @DecimalMax("1.0")
        BigDecimal topP

) {}
