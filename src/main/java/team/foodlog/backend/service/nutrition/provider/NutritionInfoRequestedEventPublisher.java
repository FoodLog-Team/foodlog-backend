package team.foodlog.backend.service.nutrition.provider;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import team.foodlog.backend.model.MealEntryItem;
import team.foodlog.backend.repository.MealEntryItemRepository;
import team.foodlog.backend.service.meal.recognition.FoodRecognitionResult;

@Component
@RequiredArgsConstructor
public class NutritionInfoRequestedEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    private final MealEntryItemRepository mealEntryItemRepository;

    @Transactional
    public void publish(FoodRecognitionResult result, Long userId, Long mealEntryId) {
        eventPublisher.publishEvent(new NutritionInfoRequestedEvent(
                mealEntryId, userId,
                result.items().stream()
                        .map(item -> new MealEntryItemDto(
                                createMealEntryItem(
                                        mealEntryId, item.name(), item.estimatedWeightGrams()
                                ), item.name(), item.estimatedWeightGrams()
                        )).toList()
        ));
    }

    @Transactional
    public void publish(
            String name, BigDecimal weight, Long userId, Long mealEntryId, Long mealEntryItemId
    ) {
        eventPublisher.publishEvent(new NutritionInfoRequestedEvent(
                mealEntryId, userId,
                List.of(new MealEntryItemDto(mealEntryItemId, name, weight))
        ));
    }

    private Long createMealEntryItem(Long mealEntryId, String name, BigDecimal weight) {
        return mealEntryItemRepository.save(new MealEntryItem(mealEntryId)
                .setName(name)
                .setGrams(weight)).getId();
    }

}
