package team.foodlog.backend.service.nutrition.provider;

import java.math.BigDecimal;

public record MealEntryItemDto(
        Long id,
        String name,
        BigDecimal weight
) {}
