package team.foodlog.backend.service.nutrition.provider.c0r;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record C0RFood(

        @NotBlank
        String id,

        @NotBlank
        String name,

        @NotNull
        @Valid
        @JsonProperty("nutrition")
        C0RNutrients nutrients

) {}
