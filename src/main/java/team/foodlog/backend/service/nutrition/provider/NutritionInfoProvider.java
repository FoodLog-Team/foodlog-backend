package team.foodlog.backend.service.nutrition.provider;

import java.util.concurrent.CompletableFuture;
import team.foodlog.backend.service.nutrition.calculator.NutritionInfo;

public interface NutritionInfoProvider {

    NutritionInfoProviderType getType();

    CompletableFuture<NutritionInfo> provide(String name);

    default int getOrder() {
        return this.getType().getOrder();
    }

}
