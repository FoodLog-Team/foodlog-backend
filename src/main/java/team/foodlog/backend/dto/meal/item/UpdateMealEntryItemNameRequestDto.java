package team.foodlog.backend.dto.meal.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(
        name = "UpdateMealEntryItemNameRequest",
        description = """
                Request payload for replacing the name of an existing food item.
                """
)
public record UpdateMealEntryItemNameRequestDto(

        @Schema(
                description = "New food name used to search the nutrition database.",
                example = "Chicken, breast, grilled",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank
        String name

) {}
