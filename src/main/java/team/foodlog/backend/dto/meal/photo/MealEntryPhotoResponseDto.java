package team.foodlog.backend.dto.meal.photo;

import team.foodlog.backend.model.enums.MealEntryPhotoSlot;
import team.foodlog.backend.model.enums.PhotoFormat;

public record MealEntryPhotoResponseDto(
        Long id,
        String url,
        PhotoFormat format,
        MealEntryPhotoSlot slot
) {}
