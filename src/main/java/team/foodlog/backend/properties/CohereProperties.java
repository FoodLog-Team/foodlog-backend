package team.foodlog.backend.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "cohere")
@Validated
public record CohereProperties(

        @NotBlank
        String apiKey,

        @NotNull
        @Valid
        Rerank rerank

) {

    public record Rerank(

            @NotBlank
            String model

    ) {}

}
