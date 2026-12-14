package team.foodlog.backend.dto.meal.item;

import java.math.BigDecimal;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;

public record PersistMealEntryItemCommand(
        Long userId,
        Long mealEntryId,
        Long mealEntryItemId,
        String name,
        BigDecimal weight,
        NutritionInfo nutritionInfo
) {}
