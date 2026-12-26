package team.foodlog.backend.service.nutrition.provider;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NutritionInfoProviderType {

    USDA(0),

    C0R(1);

    private final int order;

}
