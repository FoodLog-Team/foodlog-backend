package team.foodlog.backend.service.nutrition.provider.c0r;

import org.springframework.stereotype.Component;
import team.foodlog.backend.mapper.ToNutritionInfoMapper;
import team.foodlog.backend.service.nutrition.provider.AbstractNutritionInfoProvider;
import team.foodlog.backend.service.nutrition.provider.FoodMatcher;
import team.foodlog.backend.service.nutrition.provider.FoodSearchClient;
import team.foodlog.backend.service.nutrition.provider.FoodValidator;
import team.foodlog.backend.service.nutrition.provider.NutritionInfoProviderType;

@Component
public class C0RNutritionInfoProvider
            extends AbstractNutritionInfoProvider<C0RFood> {

    public C0RNutritionInfoProvider(
            FoodSearchClient<C0RFood> foodSearchClient,
            FoodValidator<C0RFood> foodValidator,
            FoodMatcher foodMatcher,
            ToNutritionInfoMapper<C0RFood> mapper
    ) {
        super(foodSearchClient, foodValidator, foodMatcher, mapper);
    }

    @Override
    public NutritionInfoProviderType getType() {
        return NutritionInfoProviderType.C0R;
    }

}
