package team.foodlog.backend.dto.meal.item;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import team.foodlog.backend.model.enums.MealItemFetchingStatus;

@Schema(
        description = """
                Acknowledgement that a food item's nutrition lookup has been requested.
                """
)
public record MealEntryItemNutritionInfoRequestedResponseDto(

        @Schema(description = "ID of the food item being processed.", example = "15")
        Long id,

        @Schema(
                description = "Current nutrition lookup status.",
                example = "PENDING",
                allowableValues = {"PENDING", "COMPLETED", "FAILED"}
        )
        MealItemFetchingStatus status,

        @Schema(
                description = "Timestamp when the nutrition lookup request was accepted.",
                example = "2026-11-30T15:30:02Z"
        )
        Instant processingStartedAt

) {}
