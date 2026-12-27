package team.foodlog.backend.service.nutrition.provider.c0r;

import java.util.List;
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
public class C0RFoodSearchClient implements FoodSearchClient<C0RFood> {

    private static final String PATH = "/search";

    @Qualifier(ProviderConfig.C0R_REST_CLIENT_BEAN_NAME)
    private final RestClient restClient;

    @Async(AsyncConfig.C0R_REQUEST_EXECUTOR_BEAN_NAME)
    @Override
    public CompletableFuture<List<C0RFood>> search(String name) {
        String lang = name.codePoints()
                .mapToObj(Character.UnicodeScript::of)
                .anyMatch(Character.UnicodeScript.CYRILLIC::equals)
                ? "ru" : "en";

        C0RFoodSearchResponse response = Objects.requireNonNull(restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH)
                        .queryParam("q", name)
                        .queryParam("lang", lang)
                        .build()
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(C0RFoodSearchResponse.class));

        List<C0RFood> foods = response.foods();

        if (foods == null || foods.isEmpty()) {
            log.debug("No nutrition info for {} in C0R database", name);

            throw new NutritionInfoNotFoundException(
                    "No nutrition info for '" + name + "' in C0R database"
            );
        }

        log.debug("C0R returned {} foods for '{}'",
                response.foods().size(), name);

        return CompletableFuture.completedFuture(foods);
    }
}
