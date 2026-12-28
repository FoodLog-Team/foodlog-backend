package team.foodlog.backend.service.nutrition.provider.usda;

import org.springframework.stereotype.Component;
import team.foodlog.backend.mapper.ToNutritionInfoMapper;
import team.foodlog.backend.service.nutrition.provider.AbstractNutritionInfoProvider;
import team.foodlog.backend.service.nutrition.provider.FoodMatcher;
import team.foodlog.backend.service.nutrition.provider.FoodSearchClient;
import team.foodlog.backend.service.nutrition.provider.FoodValidator;
import team.foodlog.backend.service.nutrition.provider.NutritionInfoProviderType;

@Component
public class UsdaNutritionInfoProvider
            extends AbstractNutritionInfoProvider<UsdaFood> {

    public UsdaNutritionInfoProvider(
            FoodSearchClient<UsdaFood> foodSearchClient,
            FoodValidator<UsdaFood> foodValidator,
            FoodMatcher foodMatcher,
            ToNutritionInfoMapper<UsdaFood> mapper
    ) {
        super(foodSearchClient, foodValidator, foodMatcher, mapper);
    }

    @Override
    public NutritionInfoProviderType getType() {
        return NutritionInfoProviderType.USDA;
    }

}
