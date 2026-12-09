package team.foodlog.backend.service.meal.recognition;

import java.util.List;
import team.foodlog.backend.model.enums.PlateSize;
import team.foodlog.backend.model.enums.PlateType;

public record FoodRecognitionRequestedEvent(
        Long mealEntryId,
        Long userId,
        List<Long> photoIds,
        PlateSize plateSize,
        PlateType plateType
) {}
