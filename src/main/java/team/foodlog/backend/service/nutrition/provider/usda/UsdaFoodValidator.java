package team.foodlog.backend.service.nutrition.provider.usda;

import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import team.foodlog.backend.service.nutrition.provider.FoodValidator;

@Component
@RequiredArgsConstructor
public class UsdaFoodValidator implements FoodValidator<UsdaFood> {

    private static final Set<Long> ENERGY_NUTRIENTS_IDS = Set.of(
            1008L, // kcal
            2048L, // Atwater Specific
            2047L, // Atwater General
            1062L // kJ
    );

    private static final Set<Long> REQUIRED_MACROS_IDS = Set.of(
            1005L, // carbs
            1003L, // protein
            1004L // fat
    );

    private final Validator validator;

    @Override
    public boolean isValid(UsdaFood food) {
        if (food == null || !validator.validate(food).isEmpty()) {
            return false;
        }

        Set<Long> nutrientIds = food.nutrients().stream()
                .map(UsdaNutrient::id)
                .collect(Collectors.toSet());

        return nutrientIds.stream().anyMatch(ENERGY_NUTRIENTS_IDS::contains)
                    && nutrientIds.containsAll(REQUIRED_MACROS_IDS);
    }

}
