package team.foodlog.backend.dto.meal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record UpdateMealEntryItemWeightRequestDto(

        @NotNull
        @Positive
        BigDecimal weight

) {}
