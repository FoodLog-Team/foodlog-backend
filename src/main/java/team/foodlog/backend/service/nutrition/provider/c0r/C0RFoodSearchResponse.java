package team.foodlog.backend.service.nutrition.provider.c0r;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record C0RFoodSearchResponse(
        @JsonProperty("results") List<C0RFood> foods
){}
