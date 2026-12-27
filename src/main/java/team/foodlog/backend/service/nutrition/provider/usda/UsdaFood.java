package team.foodlog.backend.service.nutrition.provider.usda;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import team.foodlog.backend.service.nutrition.provider.ProviderFood;

public record UsdaFood(

        @NotBlank
        @JsonProperty("description")
        String name,

        @NotEmpty
        @JsonProperty("foodNutrients")
        List<@Valid UsdaNutrient> nutrients

) implements ProviderFood {}
