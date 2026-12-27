package team.foodlog.backend.service.nutrition.provider.usda;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import team.foodlog.backend.config.AsyncConfig;
import team.foodlog.backend.config.ProviderConfig;
import team.foodlog.backend.exception.NutritionInfoNotFoundException;
import team.foodlog.backend.service.nutrition.provider.FoodSearchClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class UsdaFoodSearchClient implements FoodSearchClient<UsdaFood> {

    private static final String PATH = "/foods/search";

    @Qualifier(ProviderConfig.USDA_REST_CLIENT_BEAN_NAME)
    private final RestClient restClient;

    @Async(AsyncConfig.USDA_REQUEST_EXECUTOR_BEAN_NAME)
    @Override
    public CompletableFuture<List<UsdaFood>> search(String name) {
        UsdaFoodSearchResponse response = Objects.requireNonNull(restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "query", name,
                        "pageSize", 10
                ))
                .retrieve()
                .body(UsdaFoodSearchResponse.class));

        List<UsdaFood> foods = response.foods();

        if (foods == null || foods.isEmpty()) {
            log.debug("No nutrition info for {} in USDA database", name);

            throw new NutritionInfoNotFoundException(
                    "No nutrition info for '" + name + "' in USDA database");
        }

        return CompletableFuture.completedFuture(response.foods());
    }

}
