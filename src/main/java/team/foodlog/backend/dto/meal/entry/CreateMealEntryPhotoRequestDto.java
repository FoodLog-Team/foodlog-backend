package team.foodlog.backend.dto.meal.entry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import team.foodlog.backend.model.enums.MealEntryPhotoSlot;

public record CreateMealEntryPhotoRequestDto(

        @NotBlank
        String publicId,

        @NotBlank
        String version,

        @NotBlank
        String signature,

        @NotNull
        MealEntryPhotoSlot slot

) {}
