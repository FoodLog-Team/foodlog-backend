package team.foodlog.backend.service.nutrition.provider;

import java.util.List;

public record NutritionInfoRequestedEvent(
        Long mealEntryId,
        Long userId,
        List<MealEntryItemDto> items
) {}
