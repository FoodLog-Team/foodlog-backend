package team.foodlog.backend.config;

import com.cohere.api.Cohere;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import team.foodlog.backend.properties.CohereProperties;

@Configuration
@RequiredArgsConstructor
public class CohereConfig {

    private final CohereProperties properties;

    @Bean
    public Cohere cohere() {
        return Cohere.builder()
                .token(properties.apiKey())
                .clientName("foodlog")
                .timeout(3)
                .build();
    }

}
