package team.foodlog.backend.dto.meal;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record UpdateMealEntryItemNutritionRequestDto(

        @PositiveOrZero
        BigDecimal kcalPer100g,

        @PositiveOrZero
        BigDecimal carbsPer100g,

        @PositiveOrZero
        BigDecimal proteinPer100g,

        @PositiveOrZero
        BigDecimal fatPer100g

) {

    @AssertTrue(message = "At least one nutrition field must be provided")
    public boolean isAtLeastOneFieldProvided() {
        return kcalPer100g != null
                || carbsPer100g != null
                || proteinPer100g != null
                || fatPer100g != null;
    }

}
