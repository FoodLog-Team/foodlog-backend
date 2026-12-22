package team.foodlog.backend.dto.user;

import team.foodlog.backend.dto.nutrition.profile.UserNutritionProfileResponseDto;
import team.foodlog.backend.dto.nutrition.target.NutritionTargetResponseDto;

public record UserOverviewResponseDto(
        String email,
        UserNutritionProfileResponseDto userNutritionProfile,
        NutritionTargetResponseDto nutritionTarget
) {}
