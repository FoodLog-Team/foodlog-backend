package team.foodlog.backend.dto.meal.photo;

import io.swagger.v3.oas.annotations.media.Schema;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.model.enums.PhotoFormat;

@Schema(description = "Photo metadata and the URL of the stored image.")
public record MealEntryPhotoResponseDto(

        @Schema(description = "ID of the meal photo.", example = "1")
        Long id,

        @Schema(description = "URL of the stored photo.")
        String url,

        @Schema(description = "Image format.", example = "JPEG")
        PhotoFormat format,

        @Schema(description = "Photo position in the meal entry.", example = "PRIMARY")
        MealEntryPhotoSlot slot

) {}
