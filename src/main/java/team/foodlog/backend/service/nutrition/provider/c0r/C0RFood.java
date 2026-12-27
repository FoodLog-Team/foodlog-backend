package team.foodlog.backend.service.nutrition.provider.c0r;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import team.foodlog.backend.service.nutrition.provider.ProviderFood;

public record C0RFood(

        @NotBlank
        String name,

        @NotNull
        @Valid
        @JsonProperty("nutrition")
        C0RNutrients nutrients

) implements ProviderFood {}
