package team.foodlog.backend.service.nutrition.provider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface FoodSearchClient<F> {

    CompletableFuture<List<F>> search(String name);

}
