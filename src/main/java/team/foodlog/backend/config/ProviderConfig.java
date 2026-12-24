package team.foodlog.backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import team.foodlog.backend.properties.C0RProperties;
import team.foodlog.backend.properties.UsdaProperties;

@Configuration
@RequiredArgsConstructor
public class ProviderConfig {

    public static final String USDA_REST_CLIENT_BEAN_NAME = "usdaRestClient";

    public static final String C0R_REST_CLIENT_BEAN_NAME = "c0rRestClient";

    private final UsdaProperties usdaProperties;

    private final C0RProperties c0RProperties;

    @Bean(name = USDA_REST_CLIENT_BEAN_NAME)
    public RestClient usdaRestClient(
            RestClient.Builder builder
    ) {
        return builder
                .baseUrl(usdaProperties.baseUrl())
                .defaultHeader("X-Api-Key", usdaProperties.apiKey())
                .build();
    }

    @Bean(name = C0R_REST_CLIENT_BEAN_NAME)
    public RestClient c0rRestClient(
            RestClient.Builder builder
    ) {
        return builder
                .baseUrl(c0RProperties.baseUrl())
                .defaultHeader("X-API-Key", c0RProperties.apiKey())
                .build();
    }

}
