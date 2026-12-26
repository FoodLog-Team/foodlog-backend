package team.foodlog.backend.service.nutrition.provider.c0r;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record C0RNutrients(

        @NotNull
        @PositiveOrZero
        @JsonProperty("calories")
        BigDecimal kcal,

        @NotNull
        @PositiveOrZero
        @JsonProperty("carbs")
        BigDecimal carbs,

        @NotNull
        @PositiveOrZero
        @JsonProperty("proteins")
        BigDecimal protein,

        @NotNull
        @PositiveOrZero
        @JsonProperty("fats")
        BigDecimal fat

) {}
