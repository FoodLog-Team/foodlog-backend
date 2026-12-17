package team.foodlog.backend.dto.meal.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Schema(
        name = "UpdateMealEntryItemWeightRequest",
        description = """
                Request payload for replacing the weight of an existing food item.
                """
)
public record UpdateMealEntryItemWeightRequestDto(

        @Schema(
                description = "New food item weight in grams. Must be greater than zero.",
                example = "180.0",
                minimum = "0",
                exclusiveMinimum = true,
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull
        @Positive
        BigDecimal weight

) {}
