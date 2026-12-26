package team.foodlog.backend.service.nutrition.provider.usda;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record UsdaNutrient(

        @NotNull
        @JsonProperty("nutrientId")
        Long id,

        @NotNull
        @PositiveOrZero
        BigDecimal value

) {}
