package team.foodlog.backend.service.nutrition.provider.c0r;

import jakarta.validation.Validator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import team.foodlog.backend.config.AsyncConfig;
import team.foodlog.backend.config.ProviderConfig;
import team.foodlog.backend.exception.InvalidMealItemNameException;
import team.foodlog.backend.exception.NoMatchingMealItemException;
import team.foodlog.backend.exception.NutritionInfoNotFoundException;
import team.foodlog.backend.mapper.ToNutritionInfoMapper;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;
import team.foodlog.backend.service.nutrition.provider.FoodMatcher;
import team.foodlog.backend.service.nutrition.provider.NutritionInfoProvider;
import team.foodlog.backend.service.nutrition.provider.NutritionInfoProviderType;

@Component
@RequiredArgsConstructor
@Slf4j
public class C0RNutritionInfoProvider implements NutritionInfoProvider {

    private static final String PATH = "/search";

    @Qualifier(ProviderConfig.C0R_REST_CLIENT_BEAN_NAME)
    private final RestClient restClient;

    private final Validator validator;

    private final FoodMatcher foodMatcher;

    private final ToNutritionInfoMapper<C0RFood> mapper;

    @Override
    public NutritionInfoProviderType getType() {
        return NutritionInfoProviderType.C0R;
    }

    @Async(AsyncConfig.C0R_REQUEST_EXECUTOR_BEAN_NAME)
    @Override
    public CompletableFuture<NutritionInfo> provide(String name) {
        log.debug("C0R nutrition info fetching started for: {}", name);

        if (name == null || name.length() < 2) {
            throw new InvalidMealItemNameException("Invalid meal item name");
        }

        String lang = name.codePoints()
                .mapToObj(Character.UnicodeScript::of)
                .anyMatch(Character.UnicodeScript.CYRILLIC::equals)
                ? "ru" : "en";

        C0RFoodSearchResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(PATH)
                        .queryParam("q", name)
                        .queryParam("lang", lang)
                        .build()
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(C0RFoodSearchResponse.class);

        if (response == null || response.foods() == null || response.foods().isEmpty()) {
            log.debug("No nutrition info for {} in C0R database", name);

            throw new NutritionInfoNotFoundException(
                    "No nutrition info for '" + name + "' in C0R database"
            );
        }

        log.debug("C0R returned {} foods for '{}'",
                response.foods().size(), name);

        List<C0RFood> foods = response.foods().stream()
                .filter(food -> {
                    var violations = validator.validate(food);

                    if (!violations.isEmpty()) {
                        log.warn("Invalid C0R food '{}': {}",
                                food.name(),
                                violations.stream()
                                        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                                        .toList()
                        );
                    }

                    return violations.isEmpty();
                })
                .toList();

        log.debug("C0R valid foods for '{}': {}",
                name, foods.stream().map(C0RFood::name).toList());

        if (foods.isEmpty()) {
            throw new NutritionInfoNotFoundException(
                    "No valid nutrition info for '" + name + "' in USDA database"
            );
        }

        String bestMatchId = foodMatcher.findBestMatch(
                name, foods.stream().collect(Collectors.toUnmodifiableMap(
                        C0RFood::id,
                        C0RFood::name
                ))).orElseThrow(() -> new NoMatchingMealItemException(
                        "No matching food was found for '" + name + "'"
                )
        );

        C0RFood bestMatch = foods.stream()
                .filter(food -> Objects.equals(food.id(), bestMatchId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Food matcher returned an ID that does not exist in the provided foods: "
                                + bestMatchId
                ));

        log.debug("Best match was: {}", bestMatch);

        return CompletableFuture.completedFuture(mapper.map(bestMatch));
    }
}
