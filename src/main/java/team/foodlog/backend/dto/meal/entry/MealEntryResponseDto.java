package team.foodlog.backend.dto.meal.entry;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import team.foodlog.backend.dto.meal.item.MealEntryItemResponseDto;
import team.foodlog.backend.dto.meal.photo.MealEntryPhotoResponseDto;
import team.foodlog.backend.model.enums.AiConfidence;
import team.foodlog.backend.model.enums.MealAnalysisStatus;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;

@Schema(
        description = """
                Current state of a meal entry, including its food items, total weight,
                and calculated nutrition values.
                """
)
public record MealEntryResponseDto(

        @Schema(description = "ID of the meal entry.", example = "1")
        Long id,

        @Schema(description = "Name of the meal.", example = "Lasagna")
        String name,

        @Schema(
                description = "Timestamp of meal entry creation",
                example = "2026-12-10T02:31:24.630028841Z"
        )
        Instant createdAt,

        @Schema(
                description = """
                        Current processing status: PENDING, PROCESSING, COMPLETED, or FAILED.
                        """,
                example = "COMPLETED"
        )
        MealAnalysisStatus status,

        @Schema(
                description = """
                        Processing error. Null when the meal entry has no processing error.
                        """,
                example = "NUTRITION_FETCHING_FAILED",
                nullable = true
        )
        MealEntryProcessingError processingError,

        List<MealEntryPhotoResponseDto> photos,

        @Schema(
                description = "Sum of the weights of all food items in grams.",
                example = "350.0"
        )
        BigDecimal grams,

        @Schema(
                description = "Confidence of the AI food recognition (recognition only).",
                example = "HIGH"
        )
        AiConfidence aiConfidence,

        @Schema(
                description = """
                        Total calculated calories and macronutrients for the meal entry.
                        """
        )
        NutritionInfo total,

        @Schema(description = "Food items associated with this meal entry.")
        List<MealEntryItemResponseDto> items

) {}
