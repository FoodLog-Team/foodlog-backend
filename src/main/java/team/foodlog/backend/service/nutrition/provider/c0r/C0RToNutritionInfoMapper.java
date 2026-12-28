package team.foodlog.backend.service.nutrition.provider.c0r;

import java.util.Objects;
import org.springframework.stereotype.Component;
import team.foodlog.backend.mapper.ToNutritionInfoMapper;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;

@Component
public class C0RToNutritionInfoMapper implements ToNutritionInfoMapper<C0RFood> {

    @Override
    public NutritionInfo map(C0RFood from) {
        C0RNutrients nutrients = Objects.requireNonNull(from.nutrients());

        return new NutritionInfo(
                nutrients.kcal(),
                nutrients.carbs(),
                nutrients.protein(),
                nutrients.fat()
        );
    }
}
