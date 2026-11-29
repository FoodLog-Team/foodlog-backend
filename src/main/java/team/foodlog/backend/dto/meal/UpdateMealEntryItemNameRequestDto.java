package team.foodlog.backend.dto.meal;

import jakarta.validation.constraints.NotBlank;

public record UpdateMealEntryItemNameRequestDto(

        @NotBlank
        String name

) {}
