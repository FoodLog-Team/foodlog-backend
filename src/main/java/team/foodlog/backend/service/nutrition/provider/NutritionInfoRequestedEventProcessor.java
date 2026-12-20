package team.foodlog.backend.service.nutrition.provider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import team.foodlog.backend.dto.meal.item.PersistMealEntryItemCommand;
import team.foodlog.backend.exception.NutritionInfoNotFoundException;
import team.foodlog.backend.model.enums.MealEntryProcessingError;
import team.foodlog.backend.service.meal.MealEntryItemService;
import team.foodlog.backend.service.meal.MealEntryService;

@Component
@RequiredArgsConstructor
@Slf4j
public class NutritionInfoRequestedEventProcessor {

    private final NutritionInfoProviderChain providerChain;

    private final MealEntryItemService mealEntryItemService;

    private final MealEntryService mealEntryService;

    public void process(NutritionInfoRequestedEvent event) {
        AtomicBoolean providerFailed = new AtomicBoolean();

        List<CompletableFuture<Void>> futures = event.items().stream()
                        .map(item -> providerChain.provide(item.name())
                                .handle((nutritionInfo, exception) -> {
                                    if (exception == null) {
                                        return nutritionInfo;
                                    }

                                    Throwable cause = unwrapException(exception);

                                    if (cause instanceof NutritionInfoNotFoundException) {
                                        log.warn("Nutrition info not found for '{}'", item.name());
                                    } else {
                                        providerFailed.set(true);
                                        log.error("Provider failed for food '{}'",
                                                item.name(), cause);
                                    }

                                    return null;

                                })
                                .thenAccept(nutritionInfo ->
                                        mealEntryItemService.persist(
                                                new PersistMealEntryItemCommand(
                                                    event.userId(), event.mealEntryId(),
                                                    item.id(), item.name(), item.weight(),
                                                    nutritionInfo
                                )))
                        ).toList();

        CompletableFuture.allOf(
                futures.toArray(CompletableFuture[]::new)
        ).whenComplete((result, exception) -> {
            log.info("All nutrition futures completed for meal entry {}",
                    event.mealEntryId());

            try {
                if (exception != null || providerFailed.get()) {
                    log.error("Nutrition processing failed for meal entry {}",
                            event.mealEntryId(), exception);

                    mealEntryService.markFailed(
                            event.mealEntryId(),
                            event.userId(),
                            MealEntryProcessingError.NUTRITION_FETCHING_FAILED
                    );
                    return;
                }

                log.debug("Updating analysis status for meal entry {}",
                        event.mealEntryId());

                mealEntryService.updateAnalysisStatus(
                        event.mealEntryId(),
                        event.userId()
                );

                log.debug("Analysis status updated for meal entry {}",
                        event.mealEntryId());

            } catch (Exception e) {
                log.error("Failed to finalize meal entry {}",
                        event.mealEntryId(), e);
            }
        });

    }

    private Throwable unwrapException(Throwable exception) {
        while ((exception instanceof CompletionException
                || exception instanceof ExecutionException)
                && exception.getCause() != null) {
            exception = exception.getCause();
        }

        return exception;
    }

}
