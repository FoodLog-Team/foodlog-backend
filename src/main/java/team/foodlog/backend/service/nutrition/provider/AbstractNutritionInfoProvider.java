package team.foodlog.backend.service.nutrition.provider;

import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import team.foodlog.backend.exception.InvalidMealItemNameException;
import team.foodlog.backend.exception.NoMatchingMealItemException;
import team.foodlog.backend.exception.NutritionInfoNotFoundException;
import team.foodlog.backend.mapper.ToNutritionInfoMapper;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;

@RequiredArgsConstructor
@Slf4j
public abstract class AbstractNutritionInfoProvider<F extends ProviderFood>
            implements NutritionInfoProvider {

    private final FoodSearchClient<F> foodSearchClient;

    private final FoodValidator<F> foodValidator;

    private final FoodMatcher foodMatcher;

    private final ToNutritionInfoMapper<F> mapper;

    @Override
    public CompletableFuture<NutritionInfo> provide(String name) {
        log.debug("[{}] nutrition info fetching started for: {}", getType(), name);

        if (name == null || name.isBlank()) {
            throw new InvalidMealItemNameException("Meal item name is blank or null");
        }

        return foodSearchClient.search(name)
                .thenApply(foods -> {
                    log.debug("[{}] returned {} foods for '{}'",
                            getType(), foods.size(), name);

                    foods = foods.stream()
                            .filter(foodValidator::isValid)
                            .toList();

                    log.debug("[{}] valid foods for '{}': {}",
                            getType(),
                            name,
                            foods.stream().map(food -> "\"" + food.name() + "\"").toList()
                    );

                    if (foods.isEmpty()) {
                        throw new NutritionInfoNotFoundException(
                                "No valid nutrition info for '"
                                        + name + "' in [" + getType() + "] database"
                        );
                    }

                    F bestMatch = foodMatcher.findBestMatch(name, foods)
                            .orElseThrow(() -> new NoMatchingMealItemException(
                                            "No matching food in [" + getType() + "]"
                                                    + " database was found for '" + name + "'"
                            ));

                    log.debug("[{}] Best match was: {}", getType(), bestMatch.name());

                    return mapper.map(bestMatch);
                });
    }
}
