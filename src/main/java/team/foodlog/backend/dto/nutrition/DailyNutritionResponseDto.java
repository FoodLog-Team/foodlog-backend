package team.foodlog.backend.dto.nutrition;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyNutritionResponseDto(
        LocalDate date,
        BigDecimal kcal,
        BigDecimal carbs,
        BigDecimal protein,
        BigDecimal fat
) {}
