package team.foodlog.backend.dto.meal.entry;

import jakarta.validation.constraints.NotBlank;

public record UpdateMealEntryNameRequestDto(

        @NotBlank
        String name

) {}
