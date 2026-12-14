package team.foodlog.backend.dto.meal.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Schema(
        name = "UpdateMealEntryItemNutritionRequest",
        description = """
                Request payload for partially updating a food item's nutrition values per
                100 grams. At least one field must be provided. Omitted or null fields are
                left unchanged.
                """,
        example = """
                {
                    "kcalPer100g": 165.0,
                    "proteinPer100g": 31.0
                }
                """
)
public record UpdateMealEntryItemNutritionRequestDto(

        @Schema(
                description = "Energy per 100 grams in kilocalories (kcal).",
                example = "165.0",
                minimum = "0",
                nullable = true
        )
        @PositiveOrZero
        BigDecimal kcalPer100g,

        @Schema(
                description = "Carbohydrates per 100 grams in grams (g).",
                example = "0.0",
                minimum = "0",
                nullable = true
        )
        @PositiveOrZero
        BigDecimal carbsPer100g,

        @Schema(
                description = "Protein per 100 grams in grams (g).",
                example = "31.0",
                minimum = "0",
                nullable = true
        )
        @PositiveOrZero
        BigDecimal proteinPer100g,

        @Schema(
                description = "Fat per 100 grams in grams (g).",
                example = "3.6",
                minimum = "0",
                nullable = true
        )
        @PositiveOrZero
        BigDecimal fatPer100g

) {

    @Schema(hidden = true)
    @AssertTrue(message = "At least one nutrition field must be provided")
    public boolean isAtLeastOneFieldProvided() {
        return kcalPer100g != null
                || carbsPer100g != null
                || proteinPer100g != null
                || fatPer100g != null;
    }

}
